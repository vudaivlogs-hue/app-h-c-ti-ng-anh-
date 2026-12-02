package com.enziidict.app.core.network

import com.enziidict.app.feature.grammar.GrammarExercise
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
data class GrammarAiExplanationPayload(
    @SerialName("explanation_vi") val explanationVi: String = "",
    @SerialName("memory_tip_vi") val memoryTipVi: String = ""
)

@Serializable
data class GrammarAiGeneratedExercisesPayload(
    val exercises: List<GrammarExercise> = emptyList()
)

sealed interface GrammarAiExplainOutcome {
    data class Success(val explanationVi: String, val memoryTipVi: String) : GrammarAiExplainOutcome
    data class Unavailable(val reasonVi: String) : GrammarAiExplainOutcome
}

sealed interface GrammarAiGenerateOutcome {
    data class Success(val exercises: List<GrammarExercise>) : GrammarAiGenerateOutcome
    data class Unavailable(val reasonVi: String) : GrammarAiGenerateOutcome
}

@Singleton
class GeminiGrammarTutorService(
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

    suspend fun explainAnswerWithAi(
        topicTitle: String,
        questionPrompt: String,
        userAnswer: String,
        correctAnswer: String,
        baseExplanationVi: String,
        apiKey: String,
        model: String
    ): GrammarAiExplainOutcome {
        val cleanedKey = apiKey.trim()
        if (cleanedKey.isEmpty()) {
            return GrammarAiExplainOutcome.Unavailable(
                "Chưa có Gemini API Key — hãy cài đặt trong Cài đặt để dùng giải thích AI."
            )
        }

        val prompt = """
            You are an encouraging English grammar tutor for a Vietnamese learner.
            Topic: $topicTitle
            Exercise prompt: "$questionPrompt"
            Learner answer: "${userAnswer.ifBlank { "(chưa nhập)" }}"
            Expected correct answer: "$correctAnswer"
            Brief note: "$baseExplanationVi"

            Explain clearly and concisely in Vietnamese why the expected answer works, what trap the learner fell into (if any), and give 1 short practical memory tip.
            Return ONLY valid JSON:
            {
              "explanation_vi": "2-3 câu giải thích rõ bản chất ngữ pháp dễ hiểu.",
              "memory_tip_vi": "1 mẹo nhớ nhanh ngắn gọn."
            }
        """.trimIndent()

        return when (val result = executeJsonPrompt(prompt, cleanedKey, model, temperature = 0.25)) {
            is RawAiCallResult.Error -> GrammarAiExplainOutcome.Unavailable(result.messageVi)
            is RawAiCallResult.Ok -> {
                runCatching {
                    val parsed = json.decodeFromString<GrammarAiExplanationPayload>(result.jsonText)
                    val exp = parsed.explanationVi.trim()
                    val tip = parsed.memoryTipVi.trim()
                    if (exp.isEmpty()) {
                        GrammarAiExplainOutcome.Unavailable("AI chưa trả về nội dung giải thích hợp lệ.")
                    } else {
                        GrammarAiExplainOutcome.Success(explanationVi = exp, memoryTipVi = tip)
                    }
                }.getOrElse {
                    GrammarAiExplainOutcome.Unavailable("Không thể phân tích phản hồi giải thích từ AI.")
                }
            }
        }
    }

    suspend fun generateExtraExercisesWithAi(
        topicTitle: String,
        formulasSummary: String,
        levelBadge: String,
        apiKey: String,
        model: String
    ): GrammarAiGenerateOutcome {
        val cleanedKey = apiKey.trim()
        if (cleanedKey.isEmpty()) {
            return GrammarAiGenerateOutcome.Unavailable(
                "Chưa có Gemini API Key — hãy cài đặt trong Cài đặt để sinh thêm câu luyện tập."
            )
        }

        val prompt = """
            Generate 2 fresh, practical English grammar exercises for a Vietnamese learner ($levelBadge level).
            Topic: $topicTitle
            Key formulas: $formulasSummary

            Mix 1 MCQ exercise and 1 FILL_BLANK exercise.
            - For MCQ: provide exactly 4 concise "options" and valid "correct_index" (0..3).
            - For FILL_BLANK: put "_____" where the blank goes with base word cue in parentheses, and provide "accepted_answers" list (all acceptable lowercase variants) + "hint_vi".
            - Explanations MUST be clear and concise in Vietnamese ("explanation_vi").

            Respond ONLY with valid JSON:
            {
              "exercises": [
                {
                  "id": "ai_mcq_1",
                  "type": "MCQ",
                  "prompt": "Sentence with _____ blank",
                  "options": ["opt1", "opt2", "opt3", "opt4"],
                  "correct_index": 0,
                  "explanation_vi": "Giải thích ngắn gọn bằng tiếng Việt."
                },
                {
                  "id": "ai_fill_2",
                  "type": "FILL_BLANK",
                  "prompt": "Sentence with _____ (verb) cue.",
                  "accepted_answers": ["answer1"],
                  "hint_vi": "Gợi ý ngắn",
                  "explanation_vi": "Giải thích ngắn gọn bằng tiếng Việt."
                }
              ]
            }
        """.trimIndent()

        return when (val result = executeJsonPrompt(prompt, cleanedKey, model, temperature = 0.5)) {
            is RawAiCallResult.Error -> GrammarAiGenerateOutcome.Unavailable(result.messageVi)
            is RawAiCallResult.Ok -> {
                runCatching {
                    val parsed = json.decodeFromString<GrammarAiGeneratedExercisesPayload>(result.jsonText)
                    val stamp = System.currentTimeMillis()
                    val valid = parsed.exercises.mapIndexedNotNull { idx, item ->
                        val cleanedPrompt = item.prompt.trim()
                        val cleanedExp = item.explanationVi.trim().ifEmpty { "Xem lại công thức trọng tâm của chủ điểm." }
                        when (item.type.trim().uppercase()) {
                            "MCQ" -> {
                                val opts = item.options.map { it.trim() }.filter { it.isNotEmpty() }
                                if (cleanedPrompt.isNotEmpty() && opts.size >= 2 && item.correctIndex in opts.indices) {
                                    item.copy(
                                        id = "ai_${stamp}_$idx",
                                        type = "MCQ",
                                        prompt = cleanedPrompt,
                                        options = opts,
                                        explanationVi = cleanedExp,
                                        isAiGenerated = true
                                    )
                                } else null
                            }
                            "FILL_BLANK" -> {
                                val answers = item.acceptedAnswers.map { it.trim() }.filter { it.isNotEmpty() }
                                if (cleanedPrompt.isNotEmpty() && answers.isNotEmpty()) {
                                    item.copy(
                                        id = "ai_${stamp}_$idx",
                                        type = "FILL_BLANK",
                                        prompt = cleanedPrompt,
                                        acceptedAnswers = answers,
                                        hintVi = item.hintVi.trim(),
                                        explanationVi = cleanedExp,
                                        isAiGenerated = true
                                    )
                                } else null
                            }
                            else -> null
                        }
                    }
                    if (valid.isEmpty()) {
                        GrammarAiGenerateOutcome.Unavailable("AI không tạo được câu hỏi đúng định dạng. Vui lòng thử lại.")
                    } else {
                        GrammarAiGenerateOutcome.Success(valid)
                    }
                }.getOrElse {
                    GrammarAiGenerateOutcome.Unavailable("Không đọc được danh sách bài tập AI vừa tạo.")
                }
            }
        }
    }

    private sealed interface RawAiCallResult {
        data class Ok(val jsonText: String) : RawAiCallResult
        data class Error(val messageVi: String) : RawAiCallResult
    }

    private suspend fun executeJsonPrompt(
        prompt: String,
        apiKey: String,
        model: String,
        temperature: Double
    ): RawAiCallResult {
        val initialModel = GeminiModelCatalogService.normalizeModelId(model)
            .ifEmpty { GeminiModelPresets.FLASH_25 }

        val payload = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", prompt) })
                    })
                })
            })
            putJsonObject("generationConfig") {
                put("responseMimeType", "application/json")
                put("temperature", temperature)
            }
        }.toString()

        return withContext(Dispatchers.IO) {
            try {
                var attemptedModel = initialModel
                var response = postGenerateContent(attemptedModel, apiKey, payload)

                if (response.statusCode == 404 && modelCatalogService != null) {
                    val discovered = modelCatalogService.discoverModels(apiKey, forceRefresh = true)
                    val fallbackModel = (discovered as? ModelDiscoveryOutcome.Success)
                        ?.catalog
                        ?.recommendedTextModel
                        ?.let { GeminiModelCatalogService.normalizeModelId(it) }
                        ?.takeIf { it.isNotEmpty() && it != attemptedModel }

                    if (fallbackModel != null) {
                        val retryResp = postGenerateContent(fallbackModel, apiKey, payload)
                        if (retryResp.statusCode in 200..299) {
                            settingsDataStore?.saveGeminiModel(fallbackModel)
                        }
                        attemptedModel = fallbackModel
                        response = retryResp
                    }
                }

                val googleDetail = GeminiModelCatalogService.extractApiErrorMessage(json, response.body)
                    ?.let { " (${GeminiModelCatalogService.truncateDetail(it)})" }
                    .orEmpty()

                when {
                    response.statusCode in listOf(400, 401, 403) -> RawAiCallResult.Error(
                        "API Key không hợp lệ hoặc bị từ chối với \"$attemptedModel\" (HTTP ${response.statusCode})$googleDetail"
                    )
                    response.statusCode == 404 -> RawAiCallResult.Error(
                        "Model \"$attemptedModel\" không khả dụng (HTTP 404)$googleDetail"
                    )
                    response.statusCode == 429 -> RawAiCallResult.Error(
                        "API Key đang tạm hết hạn mức (HTTP 429)$googleDetail"
                    )
                    response.statusCode !in 200..299 -> RawAiCallResult.Error(
                        "Lỗi máy chủ Gemini (HTTP ${response.statusCode})$googleDetail"
                    )
                    else -> {
                        val text = runCatching {
                            val root = json.parseToJsonElement(response.body).jsonObject
                            root["candidates"]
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
                        }.getOrNull()

                        if (text.isNullOrBlank()) {
                            RawAiCallResult.Error("Gemini trả về phản hồi trống.")
                        } else {
                            val cleaned = text.trim()
                                .removePrefix("```json")
                                .removePrefix("```")
                                .removeSuffix("```")
                                .trim()
                            RawAiCallResult.Ok(cleaned)
                        }
                    }
                }
            } catch (_: UnknownHostException) {
                RawAiCallResult.Error("Không có kết nối mạng — tính năng AI cần internet.")
            } catch (_: SocketTimeoutException) {
                RawAiCallResult.Error("Kết nối AI quá thời gian chờ — vui lòng thử lại sau.")
            } catch (e: IOException) {
                RawAiCallResult.Error("Lỗi kết nối mạng (${e.message ?: "IO"}). Bạn vẫn có thể học bình thường offline.")
            }
        }
    }

    private fun postGenerateContent(modelId: String, apiKey: String, payload: String): HttpPostResponse {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$apiKey"
        return httpExecutor.postJson(url, payload)
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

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
