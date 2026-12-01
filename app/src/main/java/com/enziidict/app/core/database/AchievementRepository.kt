package com.enziidict.app.core.database

import com.enziidict.app.core.model.AchievementBadgeUi
import com.enziidict.app.core.model.AchievementCatalog
import com.enziidict.app.core.model.AchievementDefinition
import com.enziidict.app.core.model.AchievementEvaluator
import com.enziidict.app.core.model.AchievementMetricsSnapshot
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.dao.AchievementDao
import com.enziidict.app.data.local.dao.BuiltInTopicAchievementStat
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.StudyProgressDao
import com.enziidict.app.data.local.dao.WordFolderDao
import com.enziidict.app.data.local.entity.AchievementEntity
import com.enziidict.app.data.local.entity.FocusDisciplineDayEntity
import com.enziidict.app.data.local.entity.UserStreakState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class AchievementCelebrationUi(
    val definition: AchievementDefinition,
    val unlockedDate: String,
    val currentStreak: Int,
    val learnedWordsCount: Int,
    val totalXp: Int,
    val unlockedBadgesCount: Int,
    val totalBadgesCount: Int
)

@Singleton
class AchievementRepository @Inject constructor(
    private val achievementDao: AchievementDao,
    private val studyProgressDao: StudyProgressDao,
    private val savedWordDao: SavedWordDao,
    private val wordFolderDao: WordFolderDao,
    private val focusLockRepository: FocusLockRepository
) {
    private val evaluationMutex = Mutex()

    /**
     * Evaluates all current learning metrics, logs Focus Lock discipline completion for [today],
     * persists any newly reached milestones into Room, and returns newly unlocked definitions.
     */
    suspend fun evaluateAndUnlockMilestones(
        today: LocalDate = LocalDate.now()
    ): List<AchievementDefinition> = evaluationMutex.withLock {
        val nowMillis = System.currentTimeMillis()
        val focusEval = focusLockRepository.getCurrentEvaluation(
            nowMillis = nowMillis,
            today = today
        )
        if (focusEval.status == FocusLockStatus.UNLOCKED_BY_GOAL && focusEval.lockedPackages.isNotEmpty()) {
            achievementDao.insertFocusDisciplineDay(
                FocusDisciplineDayEntity(
                    dateYyyyMmDd = today.toString(),
                    unlockedAt = nowMillis
                )
            )
        }

        val streakState = studyProgressDao.getStreakState() ?: UserStreakState.default()
        val learnedCount = savedWordDao.getLearnedCount()
        val topicStats = wordFolderDao.getBuiltInTopicAchievementStats()
        val focusDays = achievementDao.getFocusDisciplineDaysCount()

        val snapshot = buildSnapshot(
            streakState = streakState,
            learnedCount = learnedCount,
            topicStats = topicStats,
            focusDisciplineDays = focusDays,
            today = today
        )

        val qualifiedIds = AchievementEvaluator.evaluateUnlockedIds(snapshot)
        if (qualifiedIds.isEmpty()) return emptyList()

        val existingIds = achievementDao.getAll().map { it.achievementId }.toSet()
        val newlyUnlocked = AchievementCatalog.ALL.filter { def ->
            def.id in qualifiedIds && def.id !in existingIds
        }
        if (newlyUnlocked.isEmpty()) return emptyList()

        val todayStr = today.toString()
        val entities = newlyUnlocked.mapIndexed { idx, def ->
            AchievementEntity(
                achievementId = def.id,
                unlockedAt = nowMillis + idx,
                unlockedDate = todayStr,
                seenByUser = false
            )
        }
        achievementDao.insertIgnore(entities)
        newlyUnlocked
    }

    fun observeBadges(today: LocalDate = LocalDate.now()): Flow<List<AchievementBadgeUi>> {
        return combine(
            achievementDao.observeAll(),
            studyProgressDao.observeStreakState(),
            savedWordDao.observeLearnedCount(),
            wordFolderDao.observeBuiltInTopicAchievementStats(),
            achievementDao.observeFocusDisciplineDaysCount()
        ) { unlockedRows, streakState, learnedCount, topicStats, focusDays ->
            val unlockedById = unlockedRows.associateBy { it.achievementId }
            val snapshot = buildSnapshot(
                streakState = streakState ?: UserStreakState.default(),
                learnedCount = learnedCount,
                topicStats = topicStats,
                focusDisciplineDays = focusDays,
                today = today
            )
            AchievementCatalog.ALL.map { def ->
                val row = unlockedById[def.id]
                val progress = AchievementEvaluator.currentValueFor(def, snapshot)
                    .coerceAtMost(def.targetValue)
                AchievementBadgeUi(
                    definition = def,
                    isUnlocked = row != null,
                    unlockedDate = row?.unlockedDate,
                    currentProgress = if (row != null) def.targetValue else progress
                )
            }
        }
    }

    fun observePendingCelebration(today: LocalDate = LocalDate.now()): Flow<AchievementCelebrationUi?> {
        return combine(
            achievementDao.observeFirstUnseen(),
            achievementDao.observeAll(),
            studyProgressDao.observeStreakState(),
            savedWordDao.observeLearnedCount(),
            studyProgressDao.observeTotalXp()
        ) { unseenRow, allUnlocked, streakState, learnedCount, totalXp ->
            val row = unseenRow ?: return@combine null
            val def = AchievementCatalog.findById(row.achievementId) ?: return@combine null
            val effectiveStreak = StreakCalculator.effectiveDisplayStreak(
                streakState ?: UserStreakState.default(),
                today
            )
            AchievementCelebrationUi(
                definition = def,
                unlockedDate = row.unlockedDate,
                currentStreak = effectiveStreak,
                learnedWordsCount = learnedCount,
                totalXp = totalXp,
                unlockedBadgesCount = allUnlocked.size,
                totalBadgesCount = AchievementCatalog.ALL.size
            )
        }
    }

    suspend fun markCelebrationSeen(achievementId: String) {
        achievementDao.markSeen(achievementId)
    }

    private fun buildSnapshot(
        streakState: UserStreakState,
        learnedCount: Int,
        topicStats: List<BuiltInTopicAchievementStat>,
        focusDisciplineDays: Int,
        today: LocalDate
    ): AchievementMetricsSnapshot {
        val currentStreak = StreakCalculator.effectiveDisplayStreak(streakState, today)
        val bestStreak = maxOf(currentStreak, streakState.longestStreak)
        val completedTopics = topicStats.count { stat ->
            (stat.wordCount > 0 && stat.learnedCount >= stat.wordCount) || stat.learnedCount >= 15
        }
        val advancedLevelsStudied = topicStats.count { stat ->
            stat.learnedCount > 0 && VocabPackLevel.isHighLevelCode(stat.cefrLevel)
        }
        return AchievementMetricsSnapshot(
            bestStreak = bestStreak,
            learnedWordsCount = learnedCount,
            completedTopicsCount = completedTopics,
            advancedLevelsStudiedCount = advancedLevelsStudied,
            focusDisciplineDaysCount = focusDisciplineDays
        )
    }
}
