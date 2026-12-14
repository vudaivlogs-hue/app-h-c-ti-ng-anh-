package com.enziidict.app.feature.listening

import com.enziidict.app.core.model.VocabPackLevel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class ListeningLevelGroup(val code: String, val labelVi: String) {
    ALL("ALL", "Tất cả"),
    A1_A2("A1_A2", "A1–A2"),
    B1_B2("B1_B2", "B1–B2"),
    C1_C2("C1_C2", "C1–C2"),
    IELTS_TOEIC("IELTS_TOEIC", "IELTS / TOEIC");

    companion object {
        fun fromCode(code: String): ListeningLevelGroup =
            entries.firstOrNull { it.code == code } ?: A1_A2
    }
}

enum class ListeningMode(val labelVi: String) {
    COMPREHENSION("Nghe hiểu"),
    DICTATION("Chép chính tả")
}

@Serializable
data class ListeningLessonsRoot(
    val lessons: List<ListeningLesson> = emptyList()
)

@Serializable
data class ListeningLesson(
    val id: String,
    @SerialName("level_group") val levelGroup: String,
    @SerialName("level_code") val levelCode: String = "",
    @SerialName("cefr_badge") val cefrBadge: String,
    @SerialName("topic_vi") val topicVi: String,
    @SerialName("title_en") val titleEn: String,
    @SerialName("title_vi") val titleVi: String,
    @SerialName("duration_label") val durationLabel: String = "",
    val lines: List<ListeningLine> = emptyList(),
    val questions: List<ListeningQuestion> = emptyList()
) {
    val resolvedLevel: VocabPackLevel
        get() = VocabPackLevel.fromCode(levelCode)
            ?: VocabPackLevel.fromCode(cefrBadge)
            ?: when {
                id.contains("toeic", ignoreCase = true) -> VocabPackLevel.TOEIC
                id.contains("ielts", ignoreCase = true) -> VocabPackLevel.IELTS
                id.contains("_a1_") -> VocabPackLevel.A1
                id.contains("_a2_") -> VocabPackLevel.A2
                id.contains("_b1_") -> VocabPackLevel.B1
                id.contains("_b2_") -> VocabPackLevel.B2
                id.contains("_c1_") -> VocabPackLevel.C1
                id.contains("_c2_") -> VocabPackLevel.C2
                levelGroup == "A1_A2" -> VocabPackLevel.A1
                levelGroup == "B1_B2" -> VocabPackLevel.B1
                levelGroup == "C1_C2" -> VocabPackLevel.C1
                else -> VocabPackLevel.IELTS
            }
}

@Serializable
data class ListeningLine(
    val speaker: String,
    @SerialName("text_en") val textEn: String,
    @SerialName("text_vi") val textVi: String
)

@Serializable
data class ListeningQuestion(
    val id: String,
    @SerialName("prompt_en") val promptEn: String,
    val options: List<String> = emptyList(),
    @SerialName("correct_index") val correctIndex: Int = 0,
    @SerialName("explanation_vi") val explanationVi: String = ""
)

object ListeningTranscriptHelper {

    fun splitTokens(sentence: String): List<String> {
        return sentence.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
    }

    fun extractLookupWord(token: String): String {
        return token
            .trim()
            .trim(',', '.', '!', '?', ';', ':', '"', '“', '”', '(', ')', '[', ']', '\'', '’')
            .lowercase()
    }
}
