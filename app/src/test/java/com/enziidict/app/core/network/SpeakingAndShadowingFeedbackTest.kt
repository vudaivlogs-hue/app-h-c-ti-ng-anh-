package com.enziidict.app.core.network

import com.enziidict.app.core.model.SpeakingLevel
import com.enziidict.app.core.model.SpeakingTopic
import com.enziidict.app.data.local.entity.SpeakingMessage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeakingAndShadowingFeedbackTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun shadowingCoach_parsesStructuredThreePartFeedback() = runBlocking {
        val rawInnerJson = """
            {
              "recognized_transcript": "Could you pick it up tomorrow morning",
              "fluency_score": 86,
              "summary_vi": "Đọc khá rõ ràng và giữ nhịp tốt.",
              "what_went_well": ["Đọc rõ cụm 'tomorrow morning' và đúng ngữ điệu câu hỏi."],
              "needs_improvement": ["Cụm 'pick it up' còn hơi rời, nên nối âm thành /pɪ-kɪ-tʌp/."],
              "natural_retry_tip_vi": "Đọc liền hơi 'pick-it-up' và nhấn nhẹ ở 'pick' và 'mor-ning'.",
              "sample_repeat_phrase": "Could you pick it up tomorrow morning?",
              "stress_notes": ["Nhấn âm 1 ở 'morning'"],
              "linking_and_rhythm_tips": ["Nối âm 'pick it up'"]
            }
        """.trimIndent()
        val envelope = wrapGeminiTextEnvelope(rawInnerJson)

        val service = GeminiShadowingCoachService(
            json = json,
            httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, envelope) }
        )

        val outcome = service.evaluateShadowing(
            targetSentence = "Could you pick it up tomorrow morning?",
            spokenTranscript = "Could you pick it up tomorrow morning",
            audioFile = null,
            apiKey = "test-key",
            model = "gemini-2.5-flash"
        )

        assertTrue(outcome is ShadowingAiOutcome.Success)
        val feedback = (outcome as ShadowingAiOutcome.Success).feedback
        assertEquals(86, feedback.fluencyScore)
        assertTrue(feedback.isGoodTurn)
        assertEquals(1, feedback.whatWentWell.size)
        assertEquals(1, feedback.needsImprovement.size)
        assertTrue(feedback.naturalRetryTipVi.contains("pick-it-up"))
        assertEquals("Could you pick it up tomorrow morning?", feedback.sampleRepeatPhrase)
    }

    @Test
    fun shadowingCoach_normalizesLegacyFieldsAndMissingApiKey() = runBlocking {
        val legacyInnerJson = """
            {
              "recognized_transcript": "",
              "fluency_score": 68,
              "summary_vi": "Nhịp đọc ổn nhưng cần nhấn trọng âm rõ hơn.",
              "stress_notes": ["Từ 'schedule' nhấn âm 1"],
              "linking_and_rhythm_tips": ["Nối âm 'check_it'"]
            }
        """.trimIndent()
        val envelope = wrapGeminiTextEnvelope(legacyInnerJson)

        val service = GeminiShadowingCoachService(
            json = json,
            httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, envelope) }
        )

        val missingOutcome = service.evaluateShadowing(
            targetSentence = "Let me check my schedule.",
            spokenTranscript = "Let me check my schedule",
            audioFile = null,
            apiKey = "",
            model = "gemini-2.5-flash"
        )
        assertTrue(missingOutcome is ShadowingAiOutcome.OfflineFallback)

        val outcome = service.evaluateShadowing(
            targetSentence = "Let me check my schedule.",
            spokenTranscript = "Let me check my schedule",
            audioFile = null,
            apiKey = "test-key",
            model = "gemini-2.5-flash"
        )
        assertTrue(outcome is ShadowingAiOutcome.Success)
        val feedback = (outcome as ShadowingAiOutcome.Success).feedback
        assertFalse(feedback.isGoodTurn)
        assertEquals("Let me check my schedule", feedback.recognizedTranscript)
        assertEquals(listOf("Nhịp đọc ổn nhưng cần nhấn trọng âm rõ hơn."), feedback.whatWentWell)
        assertEquals(2, feedback.needsImprovement.size)
        assertEquals("Nối âm 'check_it'", feedback.naturalRetryTipVi)
        assertEquals("Let me check my schedule.", feedback.sampleRepeatPhrase)
    }

    @Test
    fun speakingTurnService_parsesStructuredReplyAndThreePartFeedback() = runBlocking {
        val structuredReply = """
            {
              "reply_text": "That sounds delicious! Would you like your iced latte with oat milk or regular milk?",
              "turn_feedback": {
                "score": 82,
                "what_went_well": ["Diễn đạt rõ mong muốn gọi đồ uống."],
                "needs_improvement": ["Thay 'I want take' bằng 'I'd like to get' sẽ tự nhiên và lịch sự hơn."],
                "natural_retry_tip_vi": "Nhấn nhẹ ở 'iced latte' và đọc liền 'I'd like to get'.",
                "sample_repeat_phrase": "I'd like to get an iced latte, please."
              }
            }
        """.trimIndent()
        val envelope = wrapGeminiTextEnvelope(structuredReply)

        val service = GeminiSpeakingTurnService(
            json = json,
            httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, envelope) }
        )

        val history = listOf(
            SpeakingMessage(
                id = 1L,
                sessionId = 1L,
                speaker = "USER",
                transcript = "I want take an iced latte",
                suggestionNote = null,
                createdAt = 1000L
            )
        )

        val outcome = service.generateReply(
            topic = SpeakingTopic.CAFE,
            level = SpeakingLevel.INTERMEDIATE,
            customTopicPrompt = "",
            history = history,
            apiKey = "test-key",
            model = "gemini-2.5-flash"
        )

        assertTrue(outcome is SpeakingTurnOutcome.Success)
        val success = outcome as SpeakingTurnOutcome.Success
        assertTrue(success.replyText.contains("iced latte"))
        val fb = success.turnFeedback
        assertNotNull(fb)
        assertEquals(82, fb!!.score)
        assertTrue(fb.isGoodTurn)
        assertEquals(1, fb.whatWentWell.size)
        assertEquals(1, fb.needsImprovement.size)
        assertEquals("I'd like to get an iced latte, please.", fb.sampleRepeatPhrase)
    }

    @Test
    fun speakingTurnService_fallsBackGracefullyToPlainTextReply() = runBlocking {
        val envelope = wrapGeminiTextEnvelope("Welcome to Enzii Cafe! What can I get for you today?")
        val service = GeminiSpeakingTurnService(
            json = json,
            httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, envelope) }
        )

        val outcome = service.generateReply(
            topic = SpeakingTopic.CAFE,
            level = SpeakingLevel.BEGINNER,
            customTopicPrompt = "",
            history = emptyList(),
            apiKey = "test-key",
            model = "gemini-2.5-flash"
        )

        assertTrue(outcome is SpeakingTurnOutcome.Success)
        val success = outcome as SpeakingTurnOutcome.Success
        assertEquals("Welcome to Enzii Cafe! What can I get for you today?", success.replyText)
        assertNull(success.turnFeedback)
    }

    private fun wrapGeminiTextEnvelope(textContent: String): String {
        val escaped = textContent
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
        return """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      {
                        "text": "$escaped"
                      }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
    }
}
