package com.enziidict.app.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.model.LearningGoalDefaults
import com.enziidict.app.core.model.LearningGoalTrack
import com.enziidict.app.core.network.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val selectedTrack: LearningGoalTrack = LearningGoalTrack.COMMUNICATION_B1_B2,
    val selectedMinutes: Int = LearningGoalDefaults.DEFAULT_STUDY_MINUTES,
    val selectedCards: Int = LearningGoalDefaults.DEFAULT_DAILY_CARDS,
    val wantFocusLock: Boolean = false,
    val isSaving: Boolean = false
) {
    val estimatedDailyXpGoal: Int
        get() = LearningGoalDefaults.dailyXpGoalFor(selectedMinutes, selectedCards)
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val progressRepository: LearningProgressRepository,
    private val focusLockRepository: FocusLockRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val current = settingsDataStore.settingsFlow.first()
            val focusCfg = focusLockRepository.observeConfig().first()
            _uiState.update {
                it.copy(
                    selectedTrack = current.goalTrack,
                    selectedMinutes = current.dailyStudyMinutes,
                    selectedCards = current.dailyCardsGoal,
                    wantFocusLock = focusCfg.isEnabled
                )
            }
        }
    }

    fun selectTrack(track: LearningGoalTrack) {
        _uiState.update { it.copy(selectedTrack = track) }
    }

    fun selectMinutes(minutes: Int) {
        val suggestedCards = LearningGoalDefaults.recommendedCardsForMinutes(minutes)
        _uiState.update {
            it.copy(
                selectedMinutes = minutes,
                selectedCards = suggestedCards
            )
        }
    }

    fun selectCards(cards: Int) {
        _uiState.update { it.copy(selectedCards = cards) }
    }

    fun selectFocusLock(enabled: Boolean) {
        _uiState.update { it.copy(wantFocusLock = enabled) }
    }

    fun nextStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(2)) }
    }

    fun previousStep() {
        _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }
    }

    fun skipWithDefaults(onDone: () -> Unit) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val current = settingsDataStore.settingsFlow.first()
            val track = current.goalTrack
            val mins = current.dailyStudyMinutes
            val cards = current.dailyCardsGoal
            persistGoalSelection(track, mins, cards)
            _uiState.update { it.copy(isSaving = false) }
            onDone()
        }
    }

    fun completeSetup(
        openFocusLockSetup: Boolean,
        onFinished: (openFocusLock: Boolean) -> Unit
    ) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val state = _uiState.value
            persistGoalSelection(
                track = state.selectedTrack,
                studyMinutes = state.selectedMinutes,
                dailyCards = state.selectedCards
            )
            _uiState.update { it.copy(isSaving = false) }
            onFinished(openFocusLockSetup)
        }
    }

    private suspend fun persistGoalSelection(
        track: LearningGoalTrack,
        studyMinutes: Int,
        dailyCards: Int
    ) {
        settingsDataStore.saveLearningGoalConfig(
            goalTrack = track,
            dailyStudyMinutes = studyMinutes,
            dailyCardsGoal = dailyCards,
            markOnboardingCompleted = true
        )
        val xpGoal = LearningGoalDefaults.dailyXpGoalFor(studyMinutes, dailyCards)
        progressRepository.updateDailyXpGoal(xpGoal)
        focusLockRepository.updateGoals(
            requiredStudyMinutes = studyMinutes,
            requiredKnowledgeCount = dailyCards,
            requireBoth = false
        )
    }
}
