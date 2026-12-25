package com.enziidict.app.feature.reading

import com.enziidict.app.core.model.BilingualParagraph
import com.enziidict.app.core.model.VocabPackLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
import javax.inject.Inject
import javax.inject.Singleton

sealed interface GeneratedArticleOutcome {
    data class Success(val article: ReadingSeedArticle) : GeneratedArticleOutcome
    data class Error(val messageVi: String) : GeneratedArticleOutcome
}

@Singleton
class GeminiReadingGeneratorService @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateBilingualArticle(
        topic: String,
        level: VocabPackLevel,
        apiKey: String,
        model: String
    ): GeneratedArticleOutcome = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext GeneratedArticleOutcome.Error(
                "Chưa cấu hình Gemini API Key. Hãy thêm key trong Cài đặt hoặc dùng chế độ dán văn bản."
            )
        }
        val cleanTopic = topic.trim()
        if (cleanTopic.isEmpty()) {
            return@withContext GeneratedArticleOutcome.Error("Vui lòng nhập chủ đề bài đọc.")
        }

        val prompt = """
            Write a concise bilingual English-Vietnamese reading article about: "$cleanTopic".
            Target level: ${level.code}.
            Output strictly valid JSON matching this schema:
            {
              "title_en": "Short English title",
              "title_vi": "Tiêu đề tiếng Việt tương ứng",
              "cefr_level": "${level.code}",
              "category": "Tự tạo · AI",
              "paragraphs": [
                { "en": "English paragraph (2 sentences)", "vi": "Bản dịch tiếng Việt tự nhiên" }
              ]
            }
            Include exactly 3 or 4 paragraphs. No markdown fences or extra text.
        """.trimIndent()

        val body = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", prompt) })
                    })
                })
            })
            putJsonObject("generationConfig") {
                put("temperature", 0.6)
                put("responseMimeType", "application/json")
            }
        }.toString()

        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        runCatching {
            val req = Request.Builder()
                .url(url)
                .post(body.toRequestBody(jsonMediaType))
                .build()
            okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext GeneratedArticleOutcome.Error("Lỗi Gemini API (HTTP ${resp.code}).")
                }
                val respText = resp.body?.string().orEmpty()
                val root = json.parseToJsonElement(respText).jsonObject
                val contentText = root["candidates"]?.jsonArray?.firstOrNull()
                    ?.jsonObject?.get("content")?.jsonObject?.get("parts")
                    ?.jsonArray?.firstOrNull()?.jsonObject?.get("text")
                    ?.jsonPrimitive?.content.orEmpty()
                val cleaned = contentText.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()
                val parsed = json.decodeFromString<ReadingSeedArticle>(cleaned)
                if (parsed.paragraphs.isEmpty()) {
                    return@withContext GeneratedArticleOutcome.Error("AI trả về nội dung trống, hãy thử lại.")
                }
                GeneratedArticleOutcome.Success(
                    parsed.copy(
                        cefrLevel = level.code,
                        category = "${ReadingRepository.CUSTOM_CATEGORY_PREFIX} · AI",
                        paragraphs = parsed.paragraphs.map {
                            BilingualParagraph(it.en.trim(), it.vi.trim())
                        }
                    )
                )
            }
        }.getOrElse { ex ->
            GeneratedArticleOutcome.Error("Không thể kết nối AI: ${ex.localizedMessage ?: "mất mạng"}")
        }
    }
}
