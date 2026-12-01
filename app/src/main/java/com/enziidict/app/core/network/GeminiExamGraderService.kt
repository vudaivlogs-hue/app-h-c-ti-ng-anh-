package com.enziidict.app.core.network

import com.enziidict.app.core.model.ExamScoreFormatter
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ExamAiFeedback(
    @SerialName("score_percent") val scorePercent: Int = 0,
    @SerialName("band_label") val bandLabel: String = "",
    @SerialName("strengths_vi") val strengthsVi: List<String> = emptyList(),
    @SerialName("improvements_vi") val improvementsVi: List<String> = emptyList(),
    @SerialName("sample_answer_en") val sampleAnswerEn: String = ""
)

sealed interface ExamAiGradeOutcome {
    data class Success(val feedback: ExamAiFeedback) : ExamAiGradeOutcome
    data class OfflineFallback(
        val reasonVi: String,
        val localFeedback: ExamAiFeedback
    ) : ExamAiGradeOutcome

    data class ApiError(
        val httpCode: Int,
        val messageVi: String,
        val localFeedback: ExamAiFeedback
    ) : ExamAiGradeOutcome
}

@Singleton
class GeminiExamGraderService(
    private val json: Json,
    private val httpExecutor: GeminiHttpExecutor,
    private val modelCatalogService: GeminiModelCatalogService? = null,
    private val settingsDataStore: SettingsDataStore? = null
) {
    constructor(
        json: Json,
        httpExecutor: GeminiHttpExecutor
    ) : this(json, httpExecutor, null, null)

    @Inject
    constructor(
        json: Json,
        modelCatalogService: GeminiModelCatalogService,
        settingsDataStore: SettingsDataStore
    ) : this(json, defaultExecutor(), modelCatalogService, settingsDataStore)

    suspend fun evaluateProductiveSubmission(
        track: ExamTrack,
        skill: ExamSkill,
        promptSummary: String,
        userResponse: String,
        targetMinWords: Int,
        apiKey: String,
        model: String
    ): ExamAiGradeOutcome {
        val localFeedback = buildOfflineHeuristicFeedback(
            track = track,
            skill = skill,
            userResponse = userResponse,
            targetMinWords = targetMinWords
        )

        val cleanedResponse = userResponse.trim()
        if (cleanedResponse.isEmpty()) {
            return ExamAiGradeOutcome.OfflineFallback(
                reasonVi = "Bạn chưa nhập/nói câu trả lời cho phần ${skill.labelVi}.",
                localFeedback = localFeedback
            )
        }

        val cleanedKey = apiKey.trim()
        if (cleanedKey.isEmpty()) {
            return ExamAiGradeOutcome.OfflineFallback(
                reasonVi = "Chưa nhập Gemini API Key — đã chấm nhanh theo tiêu chí offline.",
                localFeedback = localFeedback
            )
        }

        val initialModel = GeminiModelCatalogService.normalizeModelId(model)
            .ifEmpty { GeminiModelPresets.FLASH_25 }
        val payload = buildGradingPayload(
            track = track,
            skill = skill,
            promptSummary = promptSummary,
            userResponse = cleanedResponse,
            targetMinWords = targetMinWords
        )

        return withContext(Dispatchers.IO) {
            try {
                var attemptedModel = initialModel
                var response = postGenerateContent(attemptedModel, cleanedKey, payload)

                if (response.statusCode == 404 && modelCatalogService != null) {
                    val discovered = modelCatalogService.discoverModels(cleanedKey, forceRefresh = true)
                    val fallbackModel = (discovered as? ModelDiscoveryOutcome.Success)
                        ?.catalog
                        ?.recommendedTextModel
                        ?.let { GeminiModelCatalogService.normalizeModelId(it) }
                        ?.takeIf { it.isNotEmpty() && it != attemptedModel }

                    if (fallbackModel != null) {
                        val retryResp = postGenerateContent(fallbackModel, cleanedKey, payload)
                        if (retryResp.statusCode in 200..299) {
                            settingsDataStore?.saveGeminiModel(fallbackModel)
                        }
                        attemptedModel = fallbackModel
                        response = retryResp
                    }
                }

                val googleDetail = GeminiModelCatalogService.extractApiErrorMessage(json, response.body)
                    ?.let { " Chi tiết: ${GeminiModelCatalogService.truncateDetail(it)}" }
                    .orEmpty()

                when {
                    response.statusCode in listOf(400, 401, 403) -> ExamAiGradeOutcome.ApiError(
                        response.statusCode,
                        "API Key không hợp lệ hoặc bị từ chối với model \"$attemptedModel\" (HTTP ${response.statusCode}).$googleDetail",
                        localFeedback
                    )
                    response.statusCode == 404 -> ExamAiGradeOutcome.ApiError(
                        404,
                        "Model \"$attemptedModel\" không khả dụng (HTTP 404).$googleDetail",
                        localFeedback
                    )
                    response.statusCode == 429 -> ExamAiGradeOutcome.ApiError(
                        429,
                        "API Key tạm hết hạn mức (HTTP 429) — dùng tạm điểm chấm offline.$googleDetail",
                        localFeedback
                    )
                    response.statusCode !in 200..299 -> ExamAiGradeOutcome.ApiError(
                        response.statusCode,
                        "Lỗi máy chủ Gemini (HTTP ${response.statusCode}).$googleDetail",
                        localFeedback
                    )
                    else -> parseGradingEnvelope(
                        rawEnvelope = response.body,
                        track = track,
                        skill = skill,
                        fallbackLocal = localFeedback
                    )
                }
            } catch (_: UnknownHostException) {
                ExamAiGradeOutcome.OfflineFallback(
                    "Đang ngoại tuyến — sử dụng bảng chấm tiêu chí offline.",
                    localFeedback
                )
            } catch (_: SocketTimeoutException) {
                ExamAiGradeOutcome.OfflineFallback(
                    "Kết nối Gemini quá thời gian chờ — dùng kết quả chấm offline.",
                    localFeedback
                )
            } catch (e: IOException) {
                ExamAiGradeOutcome.OfflineFallback(
                    "Không kết nối được mạng (${e.message ?: "IO error"}) — dùng kết quả chấm offline.",
                    localFeedback
                )
            }
        }
    }

    internal fun parseGradingEnvelope(
        rawEnvelope: String,
        track: ExamTrack,
        skill: ExamSkill,
        fallbackLocal: ExamAiFeedback
    ): ExamAiGradeOutcome {
        return runCatching {
            val root = json.parseToJsonElement(rawEnvelope).jsonObject
            val text = root["candidates"]
                ?.jsonArray
                ?.firstOrNull()
                ?.jsonObject
                ?.get("content")
                ?.jsonObject
                ?.get("parts")
                ?.jsonArray
                ?.firstOrNull()
                ?.jsonObject
                ?.get("text")
                ?.jsonPrimitive
                ?.content
                ?: return ExamAiGradeOutcome.ApiError(
                    500,
                    "Gemini không trả về phản hồi chấm điểm.",
                    fallbackLocal
                )

            val cleaned = text.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val parsed = json.decodeFromString<ExamAiFeedback>(cleaned)
            val pct = parsed.scorePercent.coerceIn(0, 100)
            val bandLabel = parsed.bandLabel.trim().ifEmpty {
                ExamScoreFormatter.formatScore(track, skill, isFullTest = false, scorePercent = pct)
            }
            val normalized = parsed.copy(
                scorePercent = pct,
                bandLabel = bandLabel,
                strengthsVi = parsed.strengthsVi.map { it.trim() }.filter { it.isNotEmpty() }
                    .ifEmpty { fallbackLocal.strengthsVi },
                improvementsVi = parsed.improvementsVi.map { it.trim() }.filter { it.isNotEmpty() }
                    .ifEmpty { fallbackLocal.improvementsVi },
                sampleAnswerEn = parsed.sampleAnswerEn.trim()
            )
            ExamAiGradeOutcome.Success(normalized)
        }.getOrElse { err ->
            ExamAiGradeOutcome.ApiError(
                500,
                "Không thể phân tích phản hồi AI (${err.message ?: "JSON error"}).",
                fallbackLocal
            )
        }
    }

    private fun buildGradingPayload(
        track: ExamTrack,
        skill: ExamSkill,
        promptSummary: String,
        userResponse: String,
        targetMinWords: Int
    ): String {
        val targetHint = if (targetMinWords > 0) "Target minimum words: $targetMinWords." else ""
        val prompt = """
            You are an official ${track.labelVi} ${skill.labelVi} examiner coaching a Vietnamese learner.
            Prompt: $promptSummary
            $targetHint
            Learner response:
            "$userResponse"

            Grade honestly according to ${track.labelVi} ${skill.labelVi} criteria (task achievement, coherence, lexical resource, grammar accuracy).
            Respond ONLY with valid JSON matching this schema (feedback in clear, concise Vietnamese):
            {
              "score_percent": 76,
              "band_label": "${ExamScoreFormatter.formatScore(track, skill, isFullTest = false, scorePercent = 76)}",
              "strengths_vi": [
                "Điểm làm tốt về ý tưởng, cấu trúc hoặc từ vựng (1-2 ý)"
              ],
              "improvements_vi": [
                "Điểm cần cải thiện cụ thể (ngữ pháp, liên kết ý hoặc từ vựng học thuật) (1-2 ý)"
              ],
              "sample_answer_en": "A concise 2-3 sentence model upgrade demonstrating higher-band phrasing."
            }
        """.trimIndent()

        return buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", prompt) })
                    })
                })
            })
            putJsonObject("generationConfig") {
                put("responseMimeType", "application/json")
                put("temperature", 0.25)
            }
        }.toString()
    }

    private fun postGenerateContent(modelId: String, apiKey: String, payload: String): HttpPostResponse {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        return httpExecutor.postJson(url, payload)
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun buildOfflineHeuristicFeedback(
            track: ExamTrack,
            skill: ExamSkill,
            userResponse: String,
            targetMinWords: Int
        ): ExamAiFeedback {
            val words = userResponse.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            val wordCount = words.size
            if (wordCount == 0) {
                return ExamAiFeedback(
                    scorePercent = 0,
                    bandLabel = ExamScoreFormatter.formatScore(track, skill, isFullTest = false, scorePercent = 0),
                    strengthsVi = emptyList(),
                    improvementsVi = listOf("Chưa có nội dung trả lời cho phần ${skill.labelVi}."),
                    sampleAnswerEn = ""
                )
            }

            val goalWords = if (targetMinWords > 0) targetMinWords else if (skill == ExamSkill.SPEAKING) 45 else 100
            val lengthRatio = (wordCount.toFloat() / goalWords.toFloat()).coerceIn(0f, 1.15f)
            val uniqueLexiconRatio = words.map { it.lowercase().trim(',', '.', '!', '?', ';', ':') }
                .distinct().size.toFloat() / wordCount.coerceAtLeast(1).toFloat()
            val hasConnectors = listOf("however", "moreover", "therefore", "although", "because", "while", "firstly", "overall")
                .any { conn -> userResponse.contains(conn, ignoreCase = true) }

            val rawScore = (42 + lengthRatio * 34 + uniqueLexiconRatio * 12 + if (hasConnectors) 8 else 0)
                .toInt()
                .coerceIn(30, 88)

            val strengths = buildList {
                add("Đã hoàn thành $wordCount từ trả lời bám sát yêu cầu ${skill.labelVi}.")
                if (hasConnectors) {
                    add("Có sử dụng từ nối logic giúp mạch diễn đạt rõ ràng.")
                }
            }
            val improvements = buildList {
                if (wordCount < goalWords) {
                    add("Nên mở rộng thêm khoảng ${goalWords - wordCount} từ kèm ví dụ cụ thể để đạt chuẩn $goalWords từ.")
                }
                if (!hasConnectors) {
                    add("Bổ sung từ nối như However, Consequently, For instance để tăng điểm liên kết.")
                }
                add("Nhập Gemini API Key trong Cài đặt để nhận phân tích sửa lỗi ngữ pháp & từ vựng chi tiết từ AI.")
            }

            return ExamAiFeedback(
                scorePercent = rawScore,
                bandLabel = ExamScoreFormatter.formatScore(track, skill, isFullTest = false, scorePercent = rawScore),
                strengthsVi = strengths,
                improvementsVi = improvements,
                sampleAnswerEn = ""
            )
        }

        private fun defaultExecutor(): GeminiHttpExecutor {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(35, TimeUnit.SECONDS)
                .writeTimeout(25, TimeUnit.SECONDS)
                .build()
            return GeminiHttpExecutor { url, jsonBody ->
                val req = Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(JSON_MEDIA_TYPE))
                    .build()
                client.newCall(req).execute().use { resp ->
                    HttpPostResponse(resp.code, resp.body?.string().orEmpty())
                }
            }
        }
    }
}
