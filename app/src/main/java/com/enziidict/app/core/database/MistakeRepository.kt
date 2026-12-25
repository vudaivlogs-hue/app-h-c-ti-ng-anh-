package com.enziidict.app.core.database

import com.enziidict.app.data.local.dao.MistakeDao
import com.enziidict.app.data.local.entity.MistakeItemEntity
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

enum class MistakeSourceSkill(val code: String, val labelVi: String) {
    FLASHCARD("FLASHCARD", "Flashcard"),
    GRAMMAR("GRAMMAR", "Ngữ pháp"),
    LISTENING("LISTENING", "Nghe"),
    SHADOWING("SHADOWING", "Phát âm");

    companion object {
        fun fromCode(code: String): MistakeSourceSkill =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FLASHCARD
    }
}

object MistakeAnswerChecker {
    private val stripPunctuation = Regex("[^\\p{L}\\p{N}\\s']")
    private val multiSpace = Regex("\\s+")

    fun normalize(raw: String): String {
        return raw.trim()
            .lowercase(Locale.ROOT)
            .replace(stripPunctuation, " ")
            .replace(multiSpace, " ")
            .trim()
    }

    fun isAnswerCorrect(expected: String, userInput: String): Boolean {
        val normInput = normalize(userInput)
        if (normInput.isEmpty()) return false
        val candidates = expected
            .split('/', ';', '|', ',')
            .map { normalize(it) }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        val fullNormalized = normalize(expected)
        if (fullNormalized.isNotEmpty()) candidates += fullNormalized

        return candidates.any { candidate ->
            normInput == candidate || (candidate.length >= 4 && (normInput.contains(candidate) || candidate.contains(normInput)))
        }
    }
}

@Singleton
class MistakeRepository @Inject constructor(
    private val mistakeDao: MistakeDao
) {
    fun observeActiveMistakes(): Flow<List<MistakeItemEntity>> = mistakeDao.observeActiveMistakes()

    fun observeActiveCount(): Flow<Int> = mistakeDao.observeActiveCount()

    suspend fun recordMistake(
        sourceSkill: MistakeSourceSkill,
        promptText: String,
        expectedAnswer: String,
        userAnswer: String,
        explanationVi: String = "",
        customKey: String? = null
    ) {
        val cleanPrompt = promptText.trim()
        val cleanExpected = expectedAnswer.trim()
        if (cleanPrompt.isEmpty() || cleanExpected.isEmpty()) return

        val key = customKey?.trim()?.takeIf { it.isNotEmpty() }
            ?: "${sourceSkill.code}:${MistakeAnswerChecker.normalize(cleanExpected).ifEmpty { MistakeAnswerChecker.normalize(cleanPrompt) }}"
        val existing = mistakeDao.getByKey(key)
        val now = System.currentTimeMillis()
        val entity = if (existing != null) {
            existing.copy(
                promptText = cleanPrompt,
                expectedAnswer = cleanExpected,
                userAnswer = userAnswer.trim(),
                explanationVi = explanationVi.trim().ifEmpty { existing.explanationVi },
                wrongCount = existing.wrongCount + 1,
                consecutiveCorrect = 0,
                isResolved = false,
                updatedAt = now
            )
        } else {
            MistakeItemEntity(
                mistakeKey = key,
                sourceSkill = sourceSkill.code,
                promptText = cleanPrompt,
                expectedAnswer = cleanExpected,
                userAnswer = userAnswer.trim(),
                explanationVi = explanationVi.trim(),
                wrongCount = 1,
                consecutiveCorrect = 0,
                isResolved = false,
                updatedAt = now
            )
        }
        mistakeDao.upsert(entity)
    }

    /**
     * Records a review attempt. After 2 consecutive correct answers, the mistake is automatically resolved.
     * Returns true if the mistake just became resolved.
     */
    suspend fun recordReviewOutcome(item: MistakeItemEntity, isCorrect: Boolean, userAnswer: String): Boolean {
        val now = System.currentTimeMillis()
        val updated = if (isCorrect) {
            val nextStreak = item.consecutiveCorrect + 1
            val resolved = nextStreak >= RESOLVE_STREAK_REQUIRED
            item.copy(
                consecutiveCorrect = nextStreak,
                isResolved = resolved,
                userAnswer = userAnswer.trim().ifEmpty { item.userAnswer },
                updatedAt = now
            )
        } else {
            item.copy(
                wrongCount = item.wrongCount + 1,
                consecutiveCorrect = 0,
                isResolved = false,
                userAnswer = userAnswer.trim(),
                updatedAt = now
            )
        }
        mistakeDao.upsert(updated)
        return updated.isResolved && !item.isResolved
    }

    suspend fun markResolved(item: MistakeItemEntity) {
        mistakeDao.upsert(
            item.copy(
                consecutiveCorrect = maxOf(item.consecutiveCorrect, RESOLVE_STREAK_REQUIRED),
                isResolved = true,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteMistake(id: Long) {
        mistakeDao.deleteById(id)
    }

    companion object {
        const val RESOLVE_STREAK_REQUIRED = 2
    }
}
