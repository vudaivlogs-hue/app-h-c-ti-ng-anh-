package com.enziidict.app.feature.grammar

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class GrammarCategory(val code: String, val labelVi: String) {
    ALL("ALL", "Tất cả"),
    TENSES("TENSES", "Các thì"),
    PASSIVE("PASSIVE", "Câu bị động"),
    CONDITIONALS("CONDITIONALS", "Câu điều kiện"),
    RELATIVE_CLAUSES("RELATIVE_CLAUSES", "Mệnh đề quan hệ"),
    COMPARISONS("COMPARISONS", "So sánh"),
    PREPOSITIONS_CONJUNCTIONS("PREPOSITIONS_CONJUNCTIONS", "Giới từ & Liên từ"),
    EXAM_GRAMMAR("EXAM_GRAMMAR", "TOEIC & IELTS");

    companion object {
        fun labelForCode(code: String): String =
            entries.firstOrNull { it.code == code }?.labelVi ?: code
    }
}

enum class GrammarExerciseType {
    MCQ,
    FILL_BLANK,
    WORD_ORDER;

    companion object {
        fun fromRaw(raw: String): GrammarExerciseType {
            return when (raw.trim().uppercase()) {
                "FILL_BLANK" -> FILL_BLANK
                "WORD_ORDER" -> WORD_ORDER
                else -> MCQ
            }
        }
    }
}

@Serializable
data class GrammarTopicsRoot(
    val topics: List<GrammarTopic> = emptyList()
)

@Serializable
data class GrammarTopic(
    val id: String,
    val category: String,
    @SerialName("level_badge") val levelBadge: String,
    @SerialName("title_vi") val titleVi: String,
    @SerialName("summary_vi") val summaryVi: String,
    @SerialName("usage_situations") val usageSituations: List<String> = emptyList(),
    val formulas: List<String> = emptyList(),
    val examples: List<GrammarExample> = emptyList(),
    @SerialName("common_mistakes") val commonMistakes: List<GrammarMistake> = emptyList(),
    val exercises: List<GrammarExercise> = emptyList()
)

@Serializable
data class GrammarExample(
    val en: String,
    val vi: String
)

@Serializable
data class GrammarMistake(
    @SerialName("wrong_en") val wrongEn: String,
    @SerialName("right_en") val rightEn: String,
    @SerialName("note_vi") val noteVi: String
)

@Serializable
data class GrammarExercise(
    val id: String,
    val type: String = "MCQ",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    @SerialName("correct_index") val correctIndex: Int = 0,
    @SerialName("accepted_answers") val acceptedAnswers: List<String> = emptyList(),
    @SerialName("hint_vi") val hintVi: String = "",
    @SerialName("scrambled_words") val scrambledWords: List<String> = emptyList(),
    @SerialName("correct_sentence") val correctSentence: String = "",
    @SerialName("explanation_vi") val explanationVi: String = "",
    val isAiGenerated: Boolean = false
) {
    val exerciseType: GrammarExerciseType
        get() = GrammarExerciseType.fromRaw(type)
}
