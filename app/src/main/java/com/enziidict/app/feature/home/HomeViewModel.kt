package com.enziidict.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.database.FocusLockEvaluation
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.StreakCalculator
import com.enziidict.app.core.model.LearningGoalTrack
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.core.network.UserSettings
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.entity.DailyStudyLog
import com.enziidict.app.data.local.entity.UserStreakState
import com.enziidict.app.ui.components.MascotLevel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class HomeUiState(
    val streakDays: Int = 0,
    val xpToday: Int = 0,
    val dailyXpGoal: Int = UserStreakState.DEFAULT_DAILY_XP_GOAL,
    val studiedToday: Boolean = false,
    val dueCardsCount: Int = 0,
    val learnedCount: Int = 0,
    val totalSavedCount: Int = 0,
    val masteredCount: Int = 0,
    val mascotLevel: MascotLevel = MascotLevel.BASIC,
    val goalTrack: LearningGoalTrack = LearningGoalTrack.COMMUNICATION_B1_B2,
    val focusEvaluation: FocusLockEvaluation? = null,
    val activeMistakeCount: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    progressRepository: LearningProgressRepository,
    savedWordDao: SavedWordDao,
    focusLockRepository: FocusLockRepository,
    settingsDataStore: SettingsDataStore,
    mistakeDao: com.enziidict.app.data.local.dao.MistakeDao
) : ViewModel() {

    private val nowMillis = System.currentTimeMillis() + 60_000L

    private val progressSnapshotFlow = combine(
        progressRepository.observeStreakState(),
        progressRepository.observeTodayLog(),
        savedWordDao.observeMasteredCount(),
        savedWordDao.observeLearnedCount()
    ) { streakState, todayLog, masteredCount, learnedCount ->
        ProgressSnapshot(streakState, todayLog, masteredCount, learnedCount)
    }

    private val srsCountsFlow = combine(
        savedWordDao.observeDueCount(nowMillis),
        savedWordDao.observeTotalCount()
    ) { dueCount, totalSaved ->
        dueCount to totalSaved
    }

    val uiState: StateFlow<HomeUiState> = combine(
        settingsDataStore.settingsFlow,
        progressSnapshotFlow,
        srsCountsFlow,
        focusLockRepository.observeEvaluation(),
        mistakeDao.observeActiveCount()
    ) { settings: UserSettings, progress: ProgressSnapshot, counts: Pair<Int, Int>, focusEval: FocusLockEvaluation, mistakeCount: Int ->
        val today = LocalDate.now()
        val todayEpoch = today.toEpochDay()
        val effectiveStreak = StreakCalculator.effectiveDisplayStreak(progress.streakState, today)
            .coerceAtLeast(if (progress.streakState.lastActiveDate == null) settings.streakDays else 0)
        val xpToday = progress.todayLog?.xpEarned ?: 0
        val studiedToday = xpToday > 0 || settings.lastStudyEpochDay == todayEpoch

        HomeUiState(
            streakDays = effectiveStreak,
            xpToday = xpToday,
            dailyXpGoal = progress.streakState.dailyXpGoal,
            studiedToday = studiedToday,
            dueCardsCount = counts.first,
            learnedCount = progress.learnedCount,
            totalSavedCount = counts.second,
            masteredCount = progress.masteredCount,
            mascotLevel = MascotLevel.fromMasteredCount(progress.masteredCount),
            goalTrack = settings.goalTrack,
            focusEvaluation = focusEval,
            activeMistakeCount = mistakeCount
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private data class ProgressSnapshot(
        val streakState: UserStreakState,
        val todayLog: DailyStudyLog?,
        val masteredCount: Int,
        val learnedCount: Int
    )
}
