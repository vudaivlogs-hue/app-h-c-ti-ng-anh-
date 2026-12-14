package com.enziidict.app.feature.writing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.network.ExamAiFeedback
import com.enziidict.app.core.network.ExamAiGradeOutcome
import com.enziidict.app.core.network.GeminiExamGraderService
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.SecureApiKeyStore
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.data.local.dao.WritingDao
import com.enziidict.app.data.local.entity.WritingSubmissionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class WritingUiState(
    val isLoading: Boolean = true,
    val prompts: List<WritingPrompt> = emptyList(),
    val selectedLevel: VocabPackLevel? = null,
    val activePrompt: WritingPrompt? = null,
    val draftText: String = "",
    val isSubmitting: Boolean = false,
    val showTranslation: Boolean = false,
    val showHints: Boolean = false,
    val showSampleAnswer: Boolean = false,
    val latestFeedback: ExamAiFeedback? = null,
    val gradingNoteVi: String? = null,
    val submissionsByPrompt: Map<String, List<WritingSubmissionEntity>> = emptyMap(),
    val hasApiKey: Boolean = false,
    val statusBanner: String? = null,
    val submitSequence: Int = 0
) {
    val promptsByLevel: Map<VocabPackLevel, List<WritingPrompt>>
        get() = VocabPackLevel.entries.associateWith { level ->
            prompts.filter { it.resolvedLevel == level }
        }

    val filteredPrompts: List<WritingPrompt>
        get() = selectedLevel?.let { lvl -> prompts.filter { it.resolvedLevel == lvl } } ?: prompts

    val completedPromptCount: Int
        get() = prompts.count { prompt ->
            submissionsByPrompt[prompt.id].orEmpty().any { it.scorePercent > 0 }
        }

    val currentWordCount: Int
        get() = WritingTextHelper.countWords(draftText)
}

@HiltViewModel
class WritingViewModel @Inject constructor(
    private val writingRepository: WritingRepository,
    private val writingDao: WritingDao,
    private val geminiExamGraderService: GeminiExamGraderService,
    private val secureApiKeyStore: SecureApiKeyStore,
    private val settingsDataStore: SettingsDataStore,
    private val learningProgressRepository: LearningProgressRepository,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow(WritingUiState())
    val uiState: StateFlow<WritingUiState> = _uiState.asStateFlow()

    init {
        refreshApiKeyStatus()
        viewModelScope.launch {
            val loaded = writingRepository.getPrompts()
            _uiState.update { it.copy(isLoading = false, prompts = loaded) }
        }
        viewModelScope.launch {
            writingDao.observeAllSubmissions().collect { submissions ->
                _uiState.update { state ->
                    state.copy(submissionsByPrompt = submissions.groupBy { it.promptId })
                }
            }
        }
    }

    fun refreshApiKeyStatus() {
        _uiState.update { it.copy(hasApiKey = secureApiKeyStore.getApiKey().isNotBlank()) }
    }

    fun openLevel(level: VocabPackLevel) {
        _uiState.update { it.copy(selectedLevel = level, statusBanner = null) }
    }

    fun closeLevel() {
        _uiState.update { it.copy(selectedLevel = null, statusBanner = null) }
    }

    fun openPrompt(prompt: WritingPrompt) {
        val latest = _uiState.value.submissionsByPrompt[prompt.id]?.firstOrNull()
        val parsedFeedback = latest?.aiFeedbackJson?.let { decodeFeedback(it) }
        _uiState.update {
            it.copy(
                activePrompt = prompt,
                draftText = latest?.userText.orEmpty(),
                isSubmitting = false,
                showTranslation = false,
                showHints = false,
                showSampleAnswer = false,
                latestFeedback = parsedFeedback,
                gradingNoteVi = null,
                statusBanner = null,
                hasApiKey = secureApiKeyStore.getApiKey().isNotBlank()
            )
        }
    }

    fun closePrompt() {
        _uiState.update {
            it.copy(
                activePrompt = null,
                isSubmitting = false,
                latestFeedback = null,
                gradingNoteVi = null,
                statusBanner = null
            )
        }
    }

    fun updateDraft(text: String) {
        _uiState.update { it.copy(draftText = text, statusBanner = null) }
    }

    fun appendKeyword(phrase: String) {
        _uiState.update {
            it.copy(
                draftText = WritingTextHelper.appendPhrase(it.draftText, phrase),
                statusBanner = null
            )
        }
    }

    fun toggleTranslation() {
        _uiState.update { it.copy(showTranslation = !it.showTranslation) }
    }

    fun toggleHints() {
        _uiState.update { it.copy(showHints = !it.showHints) }
    }

    fun toggleSampleAnswer() {
        _uiState.update { it.copy(showSampleAnswer = !it.showSampleAnswer) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun saveDraftOnly() {
        val prompt = _uiState.value.activePrompt ?: return
        val text = _uiState.value.draftText
        if (text.isBlank()) {
            _uiState.update { it.copy(statusBanner = "Hãy nhập nội dung trước khi lưu nháp.") }
            return
        }
        val words = WritingTextHelper.countWords(text)
        viewModelScope.launch {
            writingDao.insertSubmission(
                WritingSubmissionEntity(
                    promptId = prompt.id,
                    levelCode = prompt.resolvedLevel.code,
                    promptTitleVi = prompt.titleVi,
                    userText = text.trim(),
                    wordCount = words,
                    scorePercent = 0,
                    bandLabel = "Bản nháp",
                    aiFeedbackJson = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
            _uiState.update { it.copy(statusBanner = "Đã lưu bản nháp ($words từ).") }
        }
    }

    fun submitForFeedback() {
        val current = _uiState.value
        val prompt = current.activePrompt ?: return
        if (current.isSubmitting) return

        val trimmed = current.draftText.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "Hãy viết bài trước khi gửi chấm.") }
            return
        }

        val words = WritingTextHelper.countWords(trimmed)
        _uiState.update { it.copy(isSubmitting = true, statusBanner = null, gradingNoteVi = null) }

        viewModelScope.launch {
            val apiKey = secureApiKeyStore.getApiKey()
            val model = runCatching {
                settingsDataStore.settingsFlow.first().geminiModel
            }.getOrDefault(GeminiModelPresets.FLASH_25).ifBlank { GeminiModelPresets.FLASH_25 }

            val outcome = geminiExamGraderService.evaluateProductiveSubmission(
                track = prompt.toExamTrack(),
                skill = ExamSkill.WRITING,
                promptSummary = "${prompt.titleVi} (${prompt.taskType}): ${prompt.promptEn}",
                userResponse = trimmed,
                targetMinWords = prompt.minWords,
                apiKey = apiKey,
                model = model
            )

            val (feedback, noteVi, openSample) = when (outcome) {
                is ExamAiGradeOutcome.Success -> Triple(outcome.feedback, null, false)
                is ExamAiGradeOutcome.OfflineFallback -> Triple(outcome.localFeedback, outcome.reasonVi, true)
                is ExamAiGradeOutcome.ApiError -> Triple(outcome.localFeedback, outcome.messageVi, true)
            }

            val encodedFeedback = runCatching {
                json.encodeToString(ExamAiFeedback.serializer(), feedback)
            }.getOrNull()

            writingDao.insertSubmission(
                WritingSubmissionEntity(
                    promptId = prompt.id,
                    levelCode = prompt.resolvedLevel.code,
                    promptTitleVi = prompt.titleVi,
                    userText = trimmed,
                    wordCount = words,
                    scorePercent = feedback.scorePercent,
                    bandLabel = feedback.bandLabel,
                    aiFeedbackJson = encodedFeedback,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val award = runCatching {
                learningProgressRepository.recordWritingCompleted(scorePercent = feedback.scorePercent)
            }.getOrNull()

            val banner = buildString {
                append("Đã lưu bài viết (${feedback.scorePercent}% • ${feedback.bandLabel})")
                if (award != null && award.xpAdded > 0) {
                    append(" • +${award.xpAdded} XP")
                }
            }

            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    latestFeedback = feedback,
                    gradingNoteVi = noteVi,
                    showSampleAnswer = it.showSampleAnswer || openSample,
                    hasApiKey = apiKey.isNotBlank(),
                    statusBanner = banner,
                    submitSequence = it.submitSequence + 1
                )
            }
        }
    }

    fun restoreSubmission(submission: WritingSubmissionEntity) {
        _uiState.update {
            it.copy(
                draftText = submission.userText,
                latestFeedback = submission.aiFeedbackJson?.let { raw -> decodeFeedback(raw) },
                statusBanner = "Đã nạp lại bài viết (${submission.wordCount} từ)."
            )
        }
    }

    fun deleteSubmission(id: Long) {
        viewModelScope.launch {
            writingDao.deleteSubmission(id)
            _uiState.update { it.copy(statusBanner = "Đã xóa bản lưu.") }
        }
    }

    private fun decodeFeedback(raw: String): ExamAiFeedback? = runCatching {
        json.decodeFromString(ExamAiFeedback.serializer(), raw)
    }.getOrNull()
}
