package com.enziidict.app.feature.writing

import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.model.VocabPackLevel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WritingPromptsRoot(
    val prompts: List<WritingPrompt> = emptyList()
)

@Serializable
data class WritingPrompt(
    val id: String,
    @SerialName("level_code") val levelCode: String,
    @SerialName("task_type") val taskType: String,
    @SerialName("title_vi") val titleVi: String,
    @SerialName("prompt_en") val promptEn: String,
    @SerialName("prompt_vi") val promptVi: String,
    @SerialName("min_words") val minWords: Int,
    @SerialName("outline_vi") val outlineVi: List<String> = emptyList(),
    @SerialName("keywords_en") val keywordsEn: List<String> = emptyList(),
    @SerialName("sample_answer_en") val sampleAnswerEn: String = ""
) {
    val resolvedLevel: VocabPackLevel
        get() = VocabPackLevel.fromCode(levelCode) ?: VocabPackLevel.A1

    fun toExamTrack(): ExamTrack = when (resolvedLevel) {
        VocabPackLevel.A1, VocabPackLevel.A2, VocabPackLevel.B1 -> ExamTrack.A1_B1
        VocabPackLevel.B2, VocabPackLevel.C1, VocabPackLevel.C2 -> ExamTrack.B2_C2
        VocabPackLevel.IELTS -> ExamTrack.IELTS
        VocabPackLevel.TOEIC -> ExamTrack.TOEIC
    }
}

object WritingTextHelper {
    private val whitespaceRegex = Regex("\\s+")

    fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split(whitespaceRegex).count { it.isNotBlank() }
    }

    fun appendPhrase(currentText: String, phrase: String): String {
        val cleanPhrase = phrase.trim()
        if (cleanPhrase.isEmpty()) return currentText
        val trimmedEnd = currentText.trimEnd()
        return if (trimmedEnd.isEmpty()) {
            cleanPhrase
        } else {
            val separator = if (trimmedEnd.last().isWhitespace()) "" else " "
            "$trimmedEnd$separator$cleanPhrase"
        }
    }
}
