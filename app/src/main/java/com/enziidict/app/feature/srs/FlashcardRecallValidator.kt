package com.enziidict.app.feature.srs

import java.text.Normalizer
import java.util.Locale

enum class FlashcardRecallMode(val labelVi: String) {
    TYPE_ENGLISH("Gõ tiếng Anh"),
    TRANSLATE_VI("Dịch tiếng Việt"),
    COPY_ENGLISH("Chép từ")
}

data class RecallCheckResult(
    val isMatch: Boolean,
    val normalizedExpected: String
)

object FlashcardRecallValidator {
    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val parentheticalRegex = Regex("\\([^)]*\\)")
    private val punctuationSplitRegex = Regex("[,;/\\n|]+")
    private val nonWordRegex = Regex("[^\\p{Alnum}\\s']+")
    private val multiSpaceRegex = Regex("\\s+")
    private val edgePunctuationRegex = Regex("^[.,!?;:\"'`~()\\[\\]]+|[.,!?;:\"'`~()\\[\\]]+$")

    fun normalizeEnglish(raw: String): String {
        return raw
            .replace('’', '\'')
            .replace('‘', '\'')
            .trim()
            .replace(edgePunctuationRegex, "")
            .replace(multiSpaceRegex, " ")
            .lowercase(Locale.US)
            .trim()
    }

    fun stripVietnameseDiacritics(raw: String): String {
        val preReplaced = raw
            .replace('đ', 'd')
            .replace('Đ', 'D')
        val decomposed = Normalizer.normalize(preReplaced, Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
    }

    fun normalizeVietnamese(raw: String): String {
        val noParens = parentheticalRegex.replace(raw, " ")
        val noDiacritics = stripVietnameseDiacritics(noParens).lowercase(Locale.US)
        return nonWordRegex
            .replace(noDiacritics, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
    }

    fun extractVietnameseCandidates(meaningVi: String): List<String> {
        val parts = punctuationSplitRegex
            .split(meaningVi)
            .map { normalizeVietnamese(it) }
            .filter { it.isNotEmpty() }
        val full = normalizeVietnamese(meaningVi)
        return (parts + listOfNotNull(full.takeIf { it.isNotEmpty() })).distinct()
    }

    fun primaryVietnameseMeaning(meaningVi: String): String {
        return punctuationSplitRegex
            .split(meaningVi)
            .map { parentheticalRegex.replace(it, "").trim() }
            .firstOrNull { it.isNotEmpty() }
            ?: meaningVi.trim()
    }

    fun evaluate(
        mode: FlashcardRecallMode,
        userInput: String,
        targetWordEn: String,
        targetMeaningVi: String
    ): RecallCheckResult {
        return when (mode) {
            FlashcardRecallMode.TYPE_ENGLISH,
            FlashcardRecallMode.COPY_ENGLISH -> {
                val expected = normalizeEnglish(targetWordEn)
                val actual = normalizeEnglish(userInput)
                RecallCheckResult(
                    isMatch = expected.isNotEmpty() && actual == expected,
                    normalizedExpected = expected
                )
            }

            FlashcardRecallMode.TRANSLATE_VI -> {
                val inputNorm = normalizeVietnamese(userInput)
                val candidates = extractVietnameseCandidates(targetMeaningVi)
                val expected = candidates.firstOrNull().orEmpty()
                if (inputNorm.length < 2 || candidates.isEmpty()) {
                    return RecallCheckResult(isMatch = false, normalizedExpected = expected)
                }

                val inputTokens = inputNorm.split(' ').filter { it.length >= 2 }.toSet()
                val matched = candidates.any { cand ->
                    if (inputNorm == cand) {
                        true
                    } else if (cand.length >= 3 && inputNorm.length >= 3 && (cand.contains(inputNorm) || inputNorm.contains(cand))) {
                        val candTokens = cand.split(' ').filter { it.length >= 2 }.toSet()
                        val minTokens = minOf(inputTokens.size, candTokens.size)
                        val overlap = inputTokens.intersect(candTokens).size
                        overlap >= 1 && (minTokens == 0 || overlap * 2 >= minTokens)
                    } else {
                        false
                    }
                }
                RecallCheckResult(isMatch = matched, normalizedExpected = expected)
            }
        }
    }

    fun buildMaskedHint(
        mode: FlashcardRecallMode,
        targetWordEn: String,
        targetMeaningVi: String,
        revealFull: Boolean
    ): String {
        return when (mode) {
            FlashcardRecallMode.TYPE_ENGLISH,
            FlashcardRecallMode.COPY_ENGLISH -> {
                val cleaned = targetWordEn.trim()
                if (revealFull) {
                    "Đáp án: $cleaned"
                } else {
                    val masked = cleaned.split(' ').joinToString("   ") { token ->
                        when {
                            token.length <= 1 -> token
                            token.length <= 3 -> "${token.first()} " + List(token.length - 1) { "_" }.joinToString(" ")
                            else -> buildString {
                                append(token.first())
                                append(' ')
                                repeat(token.length - 2) { append("_ ") }
                                append(token.last())
                            }
                        }
                    }
                    "Gợi ý: $masked"
                }
            }

            FlashcardRecallMode.TRANSLATE_VI -> {
                val primary = primaryVietnameseMeaning(targetMeaningVi)
                if (revealFull) {
                    "Đáp án: $primary"
                } else {
                    val words = primary.split(multiSpaceRegex).filter { it.isNotEmpty() }
                    val snippet = when {
                        words.isEmpty() -> ""
                        words.size == 1 -> words[0].take(2) + "..."
                        else -> "${words[0]}..."
                    }
                    "Gợi ý: $snippet"
                }
            }
        }
    }
}
