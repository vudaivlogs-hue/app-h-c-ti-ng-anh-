package com.enziidict.app.core.backup

import androidx.room.withTransaction
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.data.local.entity.AchievementEntity
import com.enziidict.app.data.local.entity.BilingualArticle
import com.enziidict.app.data.local.entity.DailyStudyLog
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import com.enziidict.app.data.local.entity.FocusDisciplineDayEntity
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import com.enziidict.app.data.local.entity.MistakeItemEntity
import com.enziidict.app.data.local.entity.SavedWord
import com.enziidict.app.data.local.entity.UserStreakState
import com.enziidict.app.data.local.entity.WordFolder
import com.enziidict.app.data.local.entity.WritingSubmissionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupWordFolderDto(
    val name: String,
    val iconName: String,
    val colorHex: String,
    val createdAt: Long,
    val isBuiltIn: Boolean,
    val cefrLevel: String? = null,
    val topicKey: String? = null
)

@Serializable
data class BackupSavedWordDto(
    val wordNormalized: String,
    val pos: String,
    val folderName: String,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val lapses: Int,
    val state: String,
    val nextReviewAt: Long,
    val lastReviewedAt: Long? = null,
    val createdAt: Long
)

@Serializable
data class BackupDailyStudyLogDto(
    val dateYyyyMmDd: String,
    val wordsReviewed: Int,
    val wordsLearned: Int,
    val speakingMinutes: Int,
    val shadowingCount: Int,
    val xpEarned: Int,
    val goalCompleted: Boolean
)

@Serializable
data class BackupStreakStateDto(
    val currentStreak: Int,
    val longestStreak: Int,
    val freezeCount: Int,
    val lastActiveDate: String? = null,
    val dailyXpGoal: Int
)

@Serializable
data class BackupAchievementDto(
    val achievementId: String,
    val unlockedAt: Long,
    val unlockedDate: String,
    val seenByUser: Boolean
)

@Serializable
data class BackupListeningProgressDto(
    val lessonId: String,
    val comprehensionBestScore: Int,
    val dictationBestScore: Int,
    val completedComprehension: Boolean,
    val completedDictation: Boolean,
    val updatedAt: Long
)

@Serializable
data class BackupGrammarProgressDto(
    val topicId: String,
    val correctCount: Int,
    val totalExercises: Int,
    val bestScorePercent: Int,
    val isCompleted: Boolean,
    val updatedAt: Long
)

@Serializable
data class BackupWritingSubmissionDto(
    val promptId: String,
    val levelCode: String,
    val promptTitleVi: String,
    val userText: String,
    val wordCount: Int,
    val scorePercent: Int,
    val bandLabel: String,
    val aiFeedbackJson: String? = null,
    val updatedAt: Long
)

@Serializable
data class BackupExamAttemptDto(
    val examKey: String,
    val examType: String,
    val skill: String,
    val testNumber: Int,
    val title: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val bandOrScoreLabel: String,
    val durationSpentSec: Int,
    val aiFeedbackSummary: String? = null,
    val completedAt: Long
)

@Serializable
data class BackupMistakeDto(
    val mistakeKey: String,
    val sourceSkill: String,
    val promptText: String,
    val expectedAnswer: String,
    val userAnswer: String,
    val explanationVi: String,
    val wrongCount: Int,
    val consecutiveCorrect: Int,
    val isResolved: Boolean,
    val updatedAt: Long
)

@Serializable
data class BackupCustomArticleDto(
    val titleEn: String,
    val titleVi: String,
    val cefrLevel: String,
    val category: String,
    val paragraphsJson: String,
    val readProgress: Float,
    val updatedAt: Long
)

@Serializable
data class EnziiBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val wordFolders: List<BackupWordFolderDto> = emptyList(),
    val savedWords: List<BackupSavedWordDto> = emptyList(),
    val dailyStudyLogs: List<BackupDailyStudyLogDto> = emptyList(),
    val streakState: BackupStreakStateDto? = null,
    val achievements: List<BackupAchievementDto> = emptyList(),
    val focusDisciplineDates: List<String> = emptyList(),
    val listeningProgress: List<BackupListeningProgressDto> = emptyList(),
    val grammarProgress: List<BackupGrammarProgressDto> = emptyList(),
    val writingSubmissions: List<BackupWritingSubmissionDto> = emptyList(),
    val examAttempts: List<BackupExamAttemptDto> = emptyList(),
    val mistakeItems: List<BackupMistakeDto> = emptyList(),
    val customArticles: List<BackupCustomArticleDto> = emptyList()
)

data class BackupRestoreSummary(
    val foldersRestored: Int,
    val savedWordsRestored: Int,
    val studyLogsRestored: Int,
    val writingRestored: Int,
    val mistakesRestored: Int
)

/**
 * Exports & restores offline learning progress as portable JSON without ever touching or exporting Gemini API keys.
 */
@Singleton
class EnziiBackupManager @Inject constructor(
    private val database: EnziiDatabase,
    private val json: Json
) {
    suspend fun exportToJson(): String = withContext(Dispatchers.IO) {
        val folders = database.wordFolderDao().getAllFolders()
        val savedRows = database.savedWordDao().observeAllSavedWords().first()
        val logs = database.studyProgressDao().getAllLogs()
        val streak = database.studyProgressDao().getStreakState()
        val achievements = database.achievementDao().getAll()
        val focusDays = database.achievementDao().getAllFocusDisciplineDays()
        val listening = database.skillProgressDao().getAllListeningProgress()
        val grammar = database.skillProgressDao().getAllGrammarProgress()
        val writing = database.writingDao().getAllSubmissions()
        val exams = database.examAttemptDao().getAllAttempts()
        val mistakes = database.mistakeDao().getAllSnapshot()
        val customArticles = database.readingDao().getAllArticles()
            .filter { it.category.startsWith("Tự tạo") }

        val payload = EnziiBackupPayload(
            schemaVersion = BACKUP_SCHEMA_VERSION,
            exportedAtMillis = System.currentTimeMillis(),
            wordFolders = folders.map {
                BackupWordFolderDto(
                    name = it.name,
                    iconName = it.iconName,
                    colorHex = it.colorHex,
                    createdAt = it.createdAt,
                    isBuiltIn = it.isBuiltIn,
                    cefrLevel = it.cefrLevel,
                    topicKey = it.topicKey
                )
            },
            savedWords = savedRows.map { row ->
                BackupSavedWordDto(
                    wordNormalized = row.entry.wordNormalized,
                    pos = row.entry.pos,
                    folderName = row.savedWord.folderName,
                    easeFactor = row.savedWord.easeFactor,
                    intervalDays = row.savedWord.intervalDays,
                    repetitions = row.savedWord.repetitions,
                    lapses = row.savedWord.lapses,
                    state = row.savedWord.state,
                    nextReviewAt = row.savedWord.nextReviewAt,
                    lastReviewedAt = row.savedWord.lastReviewedAt,
                    createdAt = row.savedWord.createdAt
                )
            },
            dailyStudyLogs = logs.map {
                BackupDailyStudyLogDto(
                    dateYyyyMmDd = it.dateYyyyMmDd,
                    wordsReviewed = it.wordsReviewed,
                    wordsLearned = it.wordsLearned,
                    speakingMinutes = it.speakingMinutes,
                    shadowingCount = it.shadowingCount,
                    xpEarned = it.xpEarned,
                    goalCompleted = it.goalCompleted
                )
            },
            streakState = streak?.let {
                BackupStreakStateDto(
                    currentStreak = it.currentStreak,
                    longestStreak = it.longestStreak,
                    freezeCount = it.freezeCount,
                    lastActiveDate = it.lastActiveDate,
                    dailyXpGoal = it.dailyXpGoal
                )
            },
            achievements = achievements.map {
                BackupAchievementDto(
                    achievementId = it.achievementId,
                    unlockedAt = it.unlockedAt,
                    unlockedDate = it.unlockedDate,
                    seenByUser = it.seenByUser
                )
            },
            focusDisciplineDates = focusDays.map { it.dateYyyyMmDd },
            listeningProgress = listening.map {
                BackupListeningProgressDto(
                    lessonId = it.lessonId,
                    comprehensionBestScore = it.comprehensionBestScore,
                    dictationBestScore = it.dictationBestScore,
                    completedComprehension = it.completedComprehension,
                    completedDictation = it.completedDictation,
                    updatedAt = it.updatedAt
                )
            },
            grammarProgress = grammar.map {
                BackupGrammarProgressDto(
                    topicId = it.topicId,
                    correctCount = it.correctCount,
                    totalExercises = it.totalExercises,
                    bestScorePercent = it.bestScorePercent,
                    isCompleted = it.isCompleted,
                    updatedAt = it.updatedAt
                )
            },
            writingSubmissions = writing.map {
                BackupWritingSubmissionDto(
                    promptId = it.promptId,
                    levelCode = it.levelCode,
                    promptTitleVi = it.promptTitleVi,
                    userText = it.userText,
                    wordCount = it.wordCount,
                    scorePercent = it.scorePercent,
                    bandLabel = it.bandLabel,
                    aiFeedbackJson = it.aiFeedbackJson,
                    updatedAt = it.updatedAt
                )
            },
            examAttempts = exams.map {
                BackupExamAttemptDto(
                    examKey = it.examKey,
                    examType = it.examType,
                    skill = it.skill,
                    testNumber = it.testNumber,
                    title = it.title,
                    correctCount = it.correctCount,
                    totalQuestions = it.totalQuestions,
                    scorePercent = it.scorePercent,
                    bandOrScoreLabel = it.bandOrScoreLabel,
                    durationSpentSec = it.durationSpentSec,
                    aiFeedbackSummary = it.aiFeedbackSummary,
                    completedAt = it.completedAt
                )
            },
            mistakeItems = mistakes.map {
                BackupMistakeDto(
                    mistakeKey = it.mistakeKey,
                    sourceSkill = it.sourceSkill,
                    promptText = it.promptText,
                    expectedAnswer = it.expectedAnswer,
                    userAnswer = it.userAnswer,
                    explanationVi = it.explanationVi,
                    wrongCount = it.wrongCount,
                    consecutiveCorrect = it.consecutiveCorrect,
                    isResolved = it.isResolved,
                    updatedAt = it.updatedAt
                )
            },
            customArticles = customArticles.map {
                BackupCustomArticleDto(
                    titleEn = it.titleEn,
                    titleVi = it.titleVi,
                    cefrLevel = it.cefrLevel,
                    category = it.category,
                    paragraphsJson = it.paragraphsJson,
                    readProgress = it.readProgress,
                    updatedAt = it.updatedAt
                )
            }
        )
        json.encodeToString(payload)
    }

    suspend fun restoreFromJson(rawJson: String): Result<BackupRestoreSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = json.decodeFromString<EnziiBackupPayload>(rawJson)
            var restoredFolders = 0
            var restoredWords = 0

            database.withTransaction {
                val folderDao = database.wordFolderDao()
                val savedDao = database.savedWordDao()
                val dictDao = database.dictionaryDao()

                val folderIdByName = mutableMapOf<String, Long>()
                folderDao.getAllFolders().forEach { folderIdByName[it.name.lowercase()] = it.id }

                payload.wordFolders.forEach { dto ->
                    val existing = folderDao.findByName(dto.name)
                        ?: dto.topicKey?.let { folderDao.findByTopicKey(it) }
                    if (existing != null) {
                        folderIdByName[dto.name.lowercase()] = existing.id
                    } else {
                        val id = folderDao.insertFolder(
                            WordFolder(
                                name = dto.name,
                                iconName = dto.iconName,
                                colorHex = dto.colorHex,
                                createdAt = dto.createdAt,
                                isBuiltIn = dto.isBuiltIn,
                                cefrLevel = dto.cefrLevel,
                                topicKey = dto.topicKey
                            )
                        )
                        if (id > 0L) {
                            folderIdByName[dto.name.lowercase()] = id
                            restoredFolders++
                        } else {
                            folderDao.findByName(dto.name)?.let { folderIdByName[dto.name.lowercase()] = it.id }
                        }
                    }
                }

                payload.savedWords.forEach { dto ->
                    val folderId = folderIdByName[dto.folderName.lowercase()] ?: return@forEach
                    val candidates = dictDao.findExact(dto.wordNormalized)
                    val matchedEntry = candidates.firstOrNull { it.pos.equals(dto.pos, ignoreCase = true) }
                        ?: candidates.firstOrNull()
                        ?: return@forEach
                    val existing = savedDao.findSavedWordByFolderId(folderId, matchedEntry.id)
                    val updated = SavedWord(
                        id = existing?.id ?: 0L,
                        entryId = matchedEntry.id,
                        folderId = folderId,
                        folderName = dto.folderName,
                        easeFactor = dto.easeFactor,
                        intervalDays = dto.intervalDays,
                        repetitions = dto.repetitions,
                        lapses = dto.lapses,
                        state = dto.state,
                        nextReviewAt = dto.nextReviewAt,
                        lastReviewedAt = dto.lastReviewedAt,
                        createdAt = dto.createdAt
                    )
                    if (existing != null) {
                        savedDao.updateSavedWord(updated)
                    } else {
                        savedDao.insertSavedWord(updated)
                    }
                    restoredWords++
                }

                payload.dailyStudyLogs.forEach { dto ->
                    database.studyProgressDao().upsertLog(
                        DailyStudyLog(
                            dateYyyyMmDd = dto.dateYyyyMmDd,
                            wordsReviewed = dto.wordsReviewed,
                            wordsLearned = dto.wordsLearned,
                            speakingMinutes = dto.speakingMinutes,
                            shadowingCount = dto.shadowingCount,
                            xpEarned = dto.xpEarned,
                            goalCompleted = dto.goalCompleted
                        )
                    )
                }

                payload.streakState?.let { dto ->
                    database.studyProgressDao().upsertStreakState(
                        UserStreakState(
                            id = 1,
                            currentStreak = dto.currentStreak,
                            longestStreak = dto.longestStreak,
                            freezeCount = dto.freezeCount,
                            lastActiveDate = dto.lastActiveDate,
                            dailyXpGoal = dto.dailyXpGoal
                        )
                    )
                }

                if (payload.achievements.isNotEmpty()) {
                    database.achievementDao().insertIgnore(
                        payload.achievements.map {
                            AchievementEntity(
                                achievementId = it.achievementId,
                                unlockedAt = it.unlockedAt,
                                unlockedDate = it.unlockedDate,
                                seenByUser = it.seenByUser
                            )
                        }
                    )
                }

                payload.focusDisciplineDates.forEach { dateStr ->
                    database.achievementDao().insertFocusDisciplineDay(
                        FocusDisciplineDayEntity(dateYyyyMmDd = dateStr, unlockedAt = payload.exportedAtMillis)
                    )
                }

                payload.listeningProgress.forEach { dto ->
                    database.skillProgressDao().upsertListeningProgress(
                        ListeningProgressEntity(
                            lessonId = dto.lessonId,
                            comprehensionBestScore = dto.comprehensionBestScore,
                            dictationBestScore = dto.dictationBestScore,
                            completedComprehension = dto.completedComprehension,
                            completedDictation = dto.completedDictation,
                            updatedAt = dto.updatedAt
                        )
                    )
                }

                payload.grammarProgress.forEach { dto ->
                    database.skillProgressDao().upsertGrammarProgress(
                        GrammarProgressEntity(
                            topicId = dto.topicId,
                            correctCount = dto.correctCount,
                            totalExercises = dto.totalExercises,
                            bestScorePercent = dto.bestScorePercent,
                            isCompleted = dto.isCompleted,
                            updatedAt = dto.updatedAt
                        )
                    )
                }

                if (payload.writingSubmissions.isNotEmpty()) {
                    val writingDao = database.writingDao()
                    writingDao.deleteAllSubmissions()
                    payload.writingSubmissions.forEach { dto ->
                        writingDao.insertSubmission(
                            WritingSubmissionEntity(
                                promptId = dto.promptId,
                                levelCode = dto.levelCode,
                                promptTitleVi = dto.promptTitleVi,
                                userText = dto.userText,
                                wordCount = dto.wordCount,
                                scorePercent = dto.scorePercent,
                                bandLabel = dto.bandLabel,
                                aiFeedbackJson = dto.aiFeedbackJson,
                                updatedAt = dto.updatedAt
                            )
                        )
                    }
                }

                if (payload.examAttempts.isNotEmpty()) {
                    val examDao = database.examAttemptDao()
                    examDao.deleteAllAttempts()
                    payload.examAttempts.forEach { dto ->
                        examDao.insertAttempt(
                            ExamAttemptEntity(
                                examKey = dto.examKey,
                                examType = dto.examType,
                                skill = dto.skill,
                                testNumber = dto.testNumber,
                                title = dto.title,
                                correctCount = dto.correctCount,
                                totalQuestions = dto.totalQuestions,
                                scorePercent = dto.scorePercent,
                                bandOrScoreLabel = dto.bandOrScoreLabel,
                                durationSpentSec = dto.durationSpentSec,
                                aiFeedbackSummary = dto.aiFeedbackSummary,
                                completedAt = dto.completedAt
                            )
                        )
                    }
                }

                payload.mistakeItems.forEach { dto ->
                    val existing = database.mistakeDao().getByKey(dto.mistakeKey)
                    database.mistakeDao().upsert(
                        MistakeItemEntity(
                            id = existing?.id ?: 0L,
                            mistakeKey = dto.mistakeKey,
                            sourceSkill = dto.sourceSkill,
                            promptText = dto.promptText,
                            expectedAnswer = dto.expectedAnswer,
                            userAnswer = dto.userAnswer,
                            explanationVi = dto.explanationVi,
                            wrongCount = dto.wrongCount,
                            consecutiveCorrect = dto.consecutiveCorrect,
                            isResolved = dto.isResolved,
                            updatedAt = dto.updatedAt
                        )
                    )
                }

                val existingTitles = database.readingDao().getAllArticles().map { it.titleEn.trim().lowercase() }.toSet()
                payload.customArticles.forEach { dto ->
                    if (dto.titleEn.trim().lowercase() !in existingTitles) {
                        database.readingDao().insertArticle(
                            BilingualArticle(
                                titleEn = dto.titleEn,
                                titleVi = dto.titleVi,
                                cefrLevel = dto.cefrLevel,
                                category = dto.category,
                                paragraphsJson = dto.paragraphsJson,
                                readProgress = dto.readProgress,
                                updatedAt = dto.updatedAt
                            )
                        )
                    }
                }
            }

            BackupRestoreSummary(
                foldersRestored = restoredFolders,
                savedWordsRestored = restoredWords,
                studyLogsRestored = payload.dailyStudyLogs.size,
                writingRestored = payload.writingSubmissions.size,
                mistakesRestored = payload.mistakeItems.size
            )
        }
    }

    companion object {
        const val BACKUP_SCHEMA_VERSION = 1
    }
}
