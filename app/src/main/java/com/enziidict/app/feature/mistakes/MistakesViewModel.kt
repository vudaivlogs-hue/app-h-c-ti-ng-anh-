package com.enziidict.app.feature.mistakes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.MistakeAnswerChecker
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.data.local.entity.MistakeItemEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MistakesUiState(
    val isLoading: Boolean = true,
    val allMistakes: List<MistakeItemEntity> = emptyList(),
    val selectedSkill: MistakeSourceSkill? = null,
    val activeReviewItem: MistakeItemEntity? = null,
    val reviewInput: String = "",
    val reviewSubmitted: Boolean = false,
    val reviewWasCorrect: Boolean? = null,
    val reviewJustResolved: Boolean = false,
    val statusMessage: String? = null,
    val outcomeSequence: Int = 0
) {
    val filteredMistakes: List<MistakeItemEntity>
        get() = selectedSkill?.let { skill ->
            allMistakes.filter { it.sourceSkill.equals(skill.code, ignoreCase = true) }
        } ?: allMistakes
}

@HiltViewModel
class MistakesViewModel @Inject constructor(
    private val mistakeRepository: MistakeRepository,
    private val progressRepository: LearningProgressRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MistakesUiState())
    val uiState: StateFlow<MistakesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            mistakeRepository.observeActiveMistakes().collect { items ->
                _uiState.update { state ->
                    val currentActive = state.activeReviewItem?.let { active ->
                        items.firstOrNull { it.id == active.id } ?: active
                    }
                    state.copy(
                        isLoading = false,
                        allMistakes = items,
                        activeReviewItem = if (state.reviewSubmitted) currentActive else items.firstOrNull { it.id == state.activeReviewItem?.id }
                    )
                }
            }
        }
    }

    fun selectSkillFilter(skill: MistakeSourceSkill?) {
        _uiState.update { it.copy(selectedSkill = skill) }
    }

    fun startReview(item: MistakeItemEntity) {
        _uiState.update {
            it.copy(
                activeReviewItem = item,
                reviewInput = "",
                reviewSubmitted = false,
                reviewWasCorrect = null,
                reviewJustResolved = false,
                statusMessage = null
            )
        }
    }

    fun startQuickReview() {
        val next = _uiState.value.filteredMistakes.firstOrNull() ?: return
        startReview(next)
    }

    fun closeReview() {
        ttsManager.stop()
        _uiState.update {
            it.copy(
                activeReviewItem = null,
                reviewInput = "",
                reviewSubmitted = false,
                reviewWasCorrect = null,
                reviewJustResolved = false,
                statusMessage = null
            )
        }
    }

    fun updateReviewInput(value: String) {
        _uiState.update { it.copy(reviewInput = value) }
    }

    fun submitReviewAnswer() {
        val state = _uiState.value
        val item = state.activeReviewItem ?: return
        if (state.reviewSubmitted) return

        val input = state.reviewInput.trim()
        val isCorrect = MistakeAnswerChecker.isAnswerCorrect(item.expectedAnswer, input)
        viewModelScope.launch {
            val resolved = mistakeRepository.recordReviewOutcome(
                item = item,
                isCorrect = isCorrect,
                userAnswer = input
            )
            progressRepository.recordMistakeReviewed(resolved = resolved)
            val nextStreak = if (isCorrect) item.consecutiveCorrect + 1 else 0
            val message = when {
                resolved -> "Đã xử lý xong lỗi này! +10 XP"
                isCorrect -> "Chính xác ($nextStreak/${MistakeRepository.RESOLVE_STREAK_REQUIRED})! Làm đúng thêm 1 lần để xóa lỗi."
                else -> "Chưa khớp — thử ôn lại câu này lần sau nhé."
            }
            _uiState.update {
                it.copy(
                    reviewSubmitted = true,
                    reviewWasCorrect = isCorrect,
                    reviewJustResolved = resolved,
                    statusMessage = message,
                    outcomeSequence = it.outcomeSequence + 1
                )
            }
        }
    }

    fun revealAndKeep() {
        val item = _uiState.value.activeReviewItem ?: return
        if (_uiState.value.reviewSubmitted) return
        _uiState.update {
            it.copy(
                reviewSubmitted = true,
                reviewWasCorrect = false,
                reviewJustResolved = false,
                statusMessage = "Đáp án: ${item.expectedAnswer}"
            )
        }
    }

    fun markActiveResolved() {
        val item = _uiState.value.activeReviewItem ?: return
        viewModelScope.launch {
            mistakeRepository.markResolved(item)
            progressRepository.recordMistakeReviewed(resolved = true)
            moveToNextOrClose("Đã đánh dấu thuộc lỗi này (+10 XP).")
        }
    }

    fun nextReviewItem() {
        val state = _uiState.value
        val currentId = state.activeReviewItem?.id
        val candidates = state.filteredMistakes.filter { it.id != currentId }
        val next = candidates.firstOrNull()
        if (next != null) {
            startReview(next)
        } else {
            closeReview()
        }
    }

    fun deleteMistake(id: Long) {
        viewModelScope.launch {
            mistakeRepository.deleteMistake(id)
            if (_uiState.value.activeReviewItem?.id == id) {
                moveToNextOrClose("Đã xóa lỗi khỏi sổ tay.")
            } else {
                _uiState.update { it.copy(statusMessage = "Đã xóa lỗi.") }
            }
        }
    }

    fun speakExpected(text: String) {
        ttsManager.speak(text, TtsAccent.US, speechRate = 0.92f)
    }

    private fun moveToNextOrClose(message: String) {
        val currentId = _uiState.value.activeReviewItem?.id
        val next = _uiState.value.filteredMistakes.firstOrNull { it.id != currentId }
        if (next != null) {
            _uiState.update {
                it.copy(
                    activeReviewItem = next,
                    reviewInput = "",
                    reviewSubmitted = false,
                    reviewWasCorrect = null,
                    reviewJustResolved = false,
                    statusMessage = message
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    activeReviewItem = null,
                    reviewInput = "",
                    reviewSubmitted = false,
                    reviewWasCorrect = null,
                    reviewJustResolved = false,
                    statusMessage = message
                )
            }
        }
    }

    override fun onCleared() {
        ttsManager.stop()
        super.onCleared()
    }
}
