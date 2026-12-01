package com.enziidict.app.feature.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.ShadowingSpeechRecognizer
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamPaper
import com.enziidict.app.core.model.ExamScoreFormatter
import com.enziidict.app.core.model.ExamSection
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.network.ExamAiFeedback
import com.enziidict.app.core.network.ExamAiGradeOutcome
import com.enziidict.app.core.network.GeminiExamGraderService
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.SecureApiKeyStore
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.data.local.dao.ExamAttemptDao
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExamSubmissionResultUi(
    val correctMcqCount: Int,
    val totalMcqCount: Int,
    val overallScorePercent: Int,
    val bandOrScoreLabel: String,
    val xpEarned: Int,
    val timeSpentSec: Int,
    val timedOutAutoSubmit: Boolean,
    val sectionFeedbacks: Map<String, ExamAiFeedback>,
    val gradingNoteVi: String?
)

data class ExamRunnerUiState(
    val paper: ExamPaper? = null,
    val activeSkill: ExamSkill = ExamSkill.READING,
    val totalDurationSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val mcqAnswers: Map<String, Int> = emptyMap(),
    val productiveTexts: Map<String, String> = emptyMap(),
    val activeSpeakingSectionId: String? = null,
    val partialSpeechText: String = "",
    val ttsAccent: TtsAccent = TtsAccent.US,
    val audioRate: Float = 1.0f,
    val playingAudioSectionId: String? = null,
    val isSubmitting: Boolean = false,
    val submissionResult: ExamSubmissionResultUi? = null,
    val errorMessage: String? = null
) {
    val isNearTimeLimit: Boolean
        get() = totalDurationSeconds > 0 &&
            remainingSeconds > 0 &&
            (remainingSeconds <= 300 || remainingSeconds <= (totalDurationSeconds * 0.2f).toInt())
}

@HiltViewModel
class ExamRunnerViewModel @Inject constructor(
    private val examAttemptDao: ExamAttemptDao,
    private val progressRepository: LearningProgressRepository,
    private val geminiExamGraderService: GeminiExamGraderService,
    private val secureApiKeyStore: SecureApiKeyStore,
    private val settingsDataStore: SettingsDataStore,
    private val ttsManager: TtsManager,
    private val speechRecognizer: ShadowingSpeechRecognizer
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExamRunnerUiState())
    val uiState: StateFlow<ExamRunnerUiState> = _uiState.asStateFlow()

    val isSpeechListening: StateFlow<Boolean> = speechRecognizer.isListening

    private var timerJob: Job? = null
    private var loadedExamKey: String? = null

    fun initializeExam(config: ExamLaunchConfig) {
        if (loadedExamKey == config.examKey && _uiState.value.paper != null) return
        loadedExamKey = config.examKey
        stopHardware()
        timerJob?.cancel()

        val paper = ExamBankGenerator.buildExamPaper(config)
        val totalSecs = (config.durationMinutes.coerceAtLeast(1)) * 60
        _uiState.value = ExamRunnerUiState(
            paper = paper,
            activeSkill = config.skills.firstOrNull() ?: ExamSkill.READING,
            totalDurationSeconds = totalSecs,
            remainingSeconds = totalSecs
        )
        startCountdown()
    }

    fun selectSkillTab(skill: ExamSkill) {
        _uiState.update { it.copy(activeSkill = skill) }
    }

    fun selectMcqAnswer(questionId: String, optionIndex: Int) {
        if (_uiState.value.submissionResult != null) return
        _uiState.update { state ->
            state.copy(mcqAnswers = state.mcqAnswers + (questionId to optionIndex))
        }
    }

    fun updateProductiveText(sectionId: String, text: String) {
        if (_uiState.value.submissionResult != null) return
        _uiState.update { state ->
            state.copy(productiveTexts = state.productiveTexts + (sectionId to text))
        }
    }

    fun setTtsAccent(accent: TtsAccent) {
        _uiState.update { it.copy(ttsAccent = accent) }
    }

    fun setAudioRate(rate: Float) {
        _uiState.update { it.copy(audioRate = rate) }
    }

    fun toggleSectionAudio(section: ExamSection) {
        if (_uiState.value.playingAudioSectionId == section.id) {
            ttsManager.stop()
            _uiState.update { it.copy(playingAudioSectionId = null) }
            return
        }
        val state = _uiState.value
        _uiState.update { it.copy(playingAudioSectionId = section.id, errorMessage = null) }
        ttsManager.speak(
            text = section.passageOrScriptEn,
            accent = state.ttsAccent,
            speechRate = state.audioRate,
            onDone = {
                _uiState.update { cur ->
                    if (cur.playingAudioSectionId == section.id) cur.copy(playingAudioSectionId = null) else cur
                }
            },
            onError = { err ->
                _uiState.update { cur ->
                    cur.copy(playingAudioSectionId = null, errorMessage = err)
                }
            }
        )
    }

    fun toggleSpeakingMic(sectionId: String) {
        if (_uiState.value.submissionResult != null) return
        viewModelScope.launch(Dispatchers.Main.immediate) {
            if (speechRecognizer.isListening.value) {
                speechRecognizer.stopListening()
                return@launch
            }
            ttsManager.stop()
            _uiState.update {
                it.copy(
                    playingAudioSectionId = null,
                    activeSpeakingSectionId = sectionId,
                    partialSpeechText = "",
                    errorMessage = null
                )
            }
            speechRecognizer.startListening(
                accent = _uiState.value.ttsAccent,
                onPartialResult = { partial ->
                    _uiState.update { it.copy(partialSpeechText = partial) }
                },
                onFinalResult = { spoken ->
                    _uiState.update { state ->
                        val prev = state.productiveTexts[sectionId].orEmpty().trim()
                        val merged = if (prev.isEmpty()) spoken else "$prev $spoken"
                        state.copy(
                            activeSpeakingSectionId = null,
                            partialSpeechText = "",
                            productiveTexts = state.productiveTexts + (sectionId to merged)
                        )
                    }
                },
                onError = { msg ->
                    _uiState.update {
                        it.copy(
                            activeSpeakingSectionId = null,
                            partialSpeechText = "",
                            errorMessage = msg
                        )
                    }
                }
            )
        }
    }

    fun submitExam(timedOut: Boolean = false) {
        val currentState = _uiState.value
        val paper = currentState.paper ?: return
        if (currentState.isSubmitting || currentState.submissionResult != null) return

        timerJob?.cancel()
        stopHardware()
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val allMcqs = paper.sections.flatMap { it.questions }
            val correctMcqs = allMcqs.count { q -> currentState.mcqAnswers[q.id] == q.correctIndex }

            val productiveSections = paper.sections.filter {
                it.skill == ExamSkill.WRITING || it.skill == ExamSkill.SPEAKING
            }
            val apiKey = secureApiKeyStore.getApiKey()
            val model = settingsDataStore.settingsFlow.first().geminiModel
                .ifBlank { GeminiModelPresets.FLASH_25 }

            val aiFeedbacks = mutableMapOf<String, ExamAiFeedback>()
            val notes = mutableListOf<String>()

            for (sec in productiveSections) {
                val userText = currentState.productiveTexts[sec.id].orEmpty()
                when (
                    val outcome = geminiExamGraderService.evaluateProductiveSubmission(
                        track = paper.config.track,
                        skill = sec.skill,
                        promptSummary = sec.passageOrScriptEn,
                        userResponse = userText,
                        targetMinWords = sec.writingMinWords,
                        apiKey = apiKey,
                        model = model
                    )
                ) {
                    is ExamAiGradeOutcome.Success -> aiFeedbacks[sec.id] = outcome.feedback
                    is ExamAiGradeOutcome.OfflineFallback -> {
                        aiFeedbacks[sec.id] = outcome.localFeedback
                        notes.add(outcome.reasonVi)
                    }
                    is ExamAiGradeOutcome.ApiError -> {
                        aiFeedbacks[sec.id] = outcome.localFeedback
                        notes.add(outcome.messageVi)
                    }
                }
            }

            val mcqPercent = if (allMcqs.isNotEmpty()) {
                ((correctMcqs.toFloat() / allMcqs.size.toFloat()) * 100f).toInt()
            } else {
                null
            }
            val productivePercent = if (aiFeedbacks.isNotEmpty()) {
                aiFeedbacks.values.map { it.scorePercent }.average().toInt()
            } else {
                null
            }

            val overallPercent = when {
                mcqPercent != null && productivePercent != null -> ((mcqPercent + productivePercent) / 2)
                mcqPercent != null -> mcqPercent
                productivePercent != null -> productivePercent
                else -> 0
            }.coerceIn(0, 100)

            val isFullTest = paper.config.skills.size > 1
            val bandLabel = ExamScoreFormatter.formatScore(
                track = paper.config.track,
                skill = paper.config.skills.singleOrNull(),
                isFullTest = isFullTest,
                scorePercent = overallPercent
            )
            val spentSec = (currentState.totalDurationSeconds - currentState.remainingSeconds)
                .coerceAtLeast(1)

            val totalUnits = allMcqs.size + productiveSections.size
            val completedProductive = productiveSections.count {
                currentState.productiveTexts[it.id].orEmpty().isNotBlank()
            }
            val completedUnits = correctMcqs + completedProductive

            val summaryNote = notes.distinct().firstOrNull()
                ?: aiFeedbacks.values.firstOrNull()?.strengthsVi?.firstOrNull()

            examAttemptDao.insertAttempt(
                ExamAttemptEntity(
                    examKey = paper.config.examKey,
                    examType = paper.config.track.code,
                    skill = if (isFullTest) "FULL" else (paper.config.skills.firstOrNull()?.code ?: "READING"),
                    testNumber = paper.config.testNumber,
                    title = paper.config.title,
                    correctCount = completedUnits,
                    totalQuestions = totalUnits.coerceAtLeast(1),
                    scorePercent = overallPercent,
                    bandOrScoreLabel = bandLabel,
                    durationSpentSec = spentSec,
                    aiFeedbackSummary = summaryNote,
                    completedAt = System.currentTimeMillis()
                )
            )

            val award = progressRepository.recordExamCompleted(
                questionsCount = totalUnits.coerceAtLeast(1),
                scorePercent = overallPercent
            )

            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    submissionResult = ExamSubmissionResultUi(
                        correctMcqCount = correctMcqs,
                        totalMcqCount = allMcqs.size,
                        overallScorePercent = overallPercent,
                        bandOrScoreLabel = bandLabel,
                        xpEarned = award.xpAdded,
                        timeSpentSec = spentSec,
                        timedOutAutoSubmit = timedOut,
                        sectionFeedbacks = aiFeedbacks,
                        gradingNoteVi = notes.distinct().firstOrNull()
                    )
                )
            }
        }
    }

    fun releaseOnExit() {
        stopHardware()
    }

    override fun onCleared() {
        timerJob?.cancel()
        stopHardware()
        super.onCleared()
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val next = _uiState.value.remainingSeconds - 1
                if (next <= 0) {
                    _uiState.update { it.copy(remainingSeconds = 0) }
                    submitExam(timedOut = true)
                    break
                } else {
                    _uiState.update { it.copy(remainingSeconds = next) }
                }
            }
        }
    }

    private fun stopHardware() {
        ttsManager.stop()
        _uiState.update {
            it.copy(
                playingAudioSectionId = null,
                activeSpeakingSectionId = null,
                partialSpeechText = ""
            )
        }
        viewModelScope.launch(Dispatchers.Main.immediate) {
            speechRecognizer.stopAndDestroy()
        }
    }
}
