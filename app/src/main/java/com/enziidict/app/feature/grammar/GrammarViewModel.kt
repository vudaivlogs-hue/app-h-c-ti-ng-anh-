package com.enziidict.app.feature.grammar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.core.network.GeminiGrammarTutorService
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.GrammarAiExplainOutcome
import com.enziidict.app.core.network.GrammarAiGenerateOutcome
import com.enziidict.app.core.network.SecureApiKeyStore
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.data.local.dao.SkillProgressDao
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class GrammarDetailTab(val labelVi: String) {
    THEORY("Lý thuyết"),
    PRACTICE("Thực hành")
}

data class ExerciseSubmissionResult(
    val userAnswerText: String,
    val isCorrect: Boolean
)

data class AiExplanationState(
    val isLoading: Boolean = false,
    val explanationVi: String? = null,
    val memoryTipVi: String? = null,
    val errorVi: String? = null
)

data class GrammarUiState(
    val isLoading: Boolean = true,
    val topics: List<GrammarTopic> = emptyList(),
    val selectedCategory: GrammarCategory = GrammarCategory.ALL,
    val progressByTopicId: Map<String, GrammarProgressEntity> = emptyMap(),
    val activeTopic: GrammarTopic? = null,
    val activeTab: GrammarDetailTab = GrammarDetailTab.THEORY,
    val hasAiKey: Boolean = false,
    val extraExercises: List<GrammarExercise> = emptyList(),
    val isGeneratingExtra: Boolean = false,
    val generateErrorVi: String? = null,
    val mcqSelections: Map<String, Int> = emptyMap(),
    val fillBlankInputs: Map<String, String> = emptyMap(),
    val wordOrderSelections: Map<String, List<Int>> = emptyMap(),
    val submittedResults: Map<String, ExerciseSubmissionResult> = emptyMap(),
    val aiExplanations: Map<String, AiExplanationState> = emptyMap(),
    val sessionAwardedTopicIds: Set<String> = emptySet()
) {
    val filteredTopics: List<GrammarTopic>
        get() = if (selectedCategory == GrammarCategory.ALL) {
            topics
        } else {
            topics.filter { it.category == selectedCategory.code }
        }

    val completedTopicsCount: Int
        get() = topics.count { progressByTopicId[it.id]?.isCompleted == true }

    val allActiveExercises: List<GrammarExercise>
        get() = activeTopic?.exercises.orEmpty() + extraExercises
}

@HiltViewModel
class GrammarViewModel @Inject constructor(
    private val grammarRepository: GrammarRepository,
    private val skillProgressDao: SkillProgressDao,
    private val settingsDataStore: SettingsDataStore,
    private val secureApiKeyStore: SecureApiKeyStore,
    private val geminiGrammarTutorService: GeminiGrammarTutorService,
    private val learningProgressRepository: LearningProgressRepository,
    private val mistakeRepository: MistakeRepository,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GrammarUiState())
    val uiState: StateFlow<GrammarUiState> = _uiState.asStateFlow()

    private var currentGeminiModel: String = GeminiModelPresets.FLASH_25

    init {
        viewModelScope.launch {
            val loaded = grammarRepository.getTopics()
            _uiState.update { it.copy(isLoading = false, topics = loaded) }
        }
        viewModelScope.launch {
            skillProgressDao.observeAllGrammarProgress().collect { list ->
                _uiState.update { it.copy(progressByTopicId = list.associateBy { p -> p.topicId }) }
            }
        }
        viewModelScope.launch {
            secureApiKeyStore.apiKeyFlow.collect { key ->
                _uiState.update { it.copy(hasAiKey = key.isNotBlank()) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.settingsFlow.collect { settings ->
                currentGeminiModel = settings.geminiModel
            }
        }
    }

    fun selectCategory(category: GrammarCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun openTopic(topic: GrammarTopic) {
        ttsManager.stop()
        _uiState.update {
            it.copy(
                activeTopic = topic,
                activeTab = GrammarDetailTab.THEORY,
                extraExercises = emptyList(),
                isGeneratingExtra = false,
                generateErrorVi = null,
                mcqSelections = emptyMap(),
                fillBlankInputs = emptyMap(),
                wordOrderSelections = emptyMap(),
                submittedResults = emptyMap(),
                aiExplanations = emptyMap()
            )
        }
    }

    fun closeTopic() {
        ttsManager.stop()
        _uiState.update { it.copy(activeTopic = null) }
    }

    fun switchTab(tab: GrammarDetailTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun speakExample(textEn: String) {
        ttsManager.speak(text = textEn, accent = TtsAccent.US, speechRate = 0.95f)
    }

    fun submitMcq(exercise: GrammarExercise, selectedIndex: Int) {
        if (exercise.id in _uiState.value.submittedResults) return
        val selectedLabel = exercise.options.getOrNull(selectedIndex).orEmpty()
        val isCorrect = selectedIndex == exercise.correctIndex
        _uiState.update { state ->
            state.copy(
                mcqSelections = state.mcqSelections + (exercise.id to selectedIndex),
                submittedResults = state.submittedResults + (
                    exercise.id to ExerciseSubmissionResult(
                        userAnswerText = selectedLabel,
                        isCorrect = isCorrect
                    )
                )
            )
        }
        if (!isCorrect) {
            val expected = exercise.options.getOrNull(exercise.correctIndex).orEmpty()
            viewModelScope.launch {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.GRAMMAR,
                    promptText = exercise.prompt,
                    expectedAnswer = expected,
                    userAnswer = selectedLabel,
                    explanationVi = exercise.explanationVi,
                    customKey = "GRAMMAR:${exercise.id}"
                )
            }
        }
        persistTopicProgressIfNeeded()
    }

    fun updateFillBlankInput(exerciseId: String, text: String) {
        if (exerciseId in _uiState.value.submittedResults) return
        _uiState.update { state ->
            state.copy(fillBlankInputs = state.fillBlankInputs + (exerciseId to text))
        }
    }

    fun submitFillBlank(exercise: GrammarExercise) {
        if (exercise.id in _uiState.value.submittedResults) return
        val rawInput = _uiState.value.fillBlankInputs[exercise.id].orEmpty().trim()
        if (rawInput.isEmpty()) return

        val normalizedInput = normalizeGrammarText(rawInput)
        val isCorrect = exercise.acceptedAnswers.any { accepted ->
            normalizeGrammarText(accepted) == normalizedInput
        }
        _uiState.update { state ->
            state.copy(
                submittedResults = state.submittedResults + (
                    exercise.id to ExerciseSubmissionResult(
                        userAnswerText = rawInput,
                        isCorrect = isCorrect
                    )
                )
            )
        }
        if (!isCorrect) {
            viewModelScope.launch {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.GRAMMAR,
                    promptText = exercise.prompt,
                    expectedAnswer = exercise.acceptedAnswers.firstOrNull().orEmpty(),
                    userAnswer = rawInput,
                    explanationVi = exercise.explanationVi,
                    customKey = "GRAMMAR:${exercise.id}"
                )
            }
        }
        persistTopicProgressIfNeeded()
    }

    fun tapWordOrderBankToken(exerciseId: String, tokenIndex: Int) {
        if (exerciseId in _uiState.value.submittedResults) return
        _uiState.update { state ->
            val current = state.wordOrderSelections[exerciseId].orEmpty()
            if (tokenIndex in current) return@update state
            state.copy(
                wordOrderSelections = state.wordOrderSelections + (exerciseId to (current + tokenIndex))
            )
        }
    }

    fun removeWordOrderPlacedAt(exerciseId: String, placedPosition: Int) {
        if (exerciseId in _uiState.value.submittedResults) return
        _uiState.update { state ->
            val current = state.wordOrderSelections[exerciseId].orEmpty()
            if (placedPosition !in current.indices) return@update state
            val updated = current.toMutableList().apply { removeAt(placedPosition) }
            state.copy(wordOrderSelections = state.wordOrderSelections + (exerciseId to updated))
        }
    }

    fun resetWordOrder(exerciseId: String) {
        if (exerciseId in _uiState.value.submittedResults) return
        _uiState.update { state ->
            state.copy(wordOrderSelections = state.wordOrderSelections - exerciseId)
        }
    }

    fun submitWordOrder(exercise: GrammarExercise) {
        if (exercise.id in _uiState.value.submittedResults) return
        val selectedIndices = _uiState.value.wordOrderSelections[exercise.id].orEmpty()
        if (selectedIndices.isEmpty()) return

        val assembled = selectedIndices
            .mapNotNull { exercise.scrambledWords.getOrNull(it) }
            .joinToString(" ")
        val isCorrect = normalizeGrammarSentence(assembled) == normalizeGrammarSentence(exercise.correctSentence)
        _uiState.update { state ->
            state.copy(
                submittedResults = state.submittedResults + (
                    exercise.id to ExerciseSubmissionResult(
                        userAnswerText = assembled,
                        isCorrect = isCorrect
                    )
                )
            )
        }
        if (!isCorrect) {
            viewModelScope.launch {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.GRAMMAR,
                    promptText = exercise.prompt,
                    expectedAnswer = exercise.correctSentence,
                    userAnswer = assembled,
                    explanationVi = exercise.explanationVi,
                    customKey = "GRAMMAR:${exercise.id}"
                )
            }
        }
        persistTopicProgressIfNeeded()
    }

    fun resetPracticeSession() {
        _uiState.update {
            it.copy(
                mcqSelections = emptyMap(),
                fillBlankInputs = emptyMap(),
                wordOrderSelections = emptyMap(),
                submittedResults = emptyMap(),
                aiExplanations = emptyMap(),
                generateErrorVi = null
            )
        }
    }

    fun requestAiExplanation(exercise: GrammarExercise) {
        val state = _uiState.value
        val topic = state.activeTopic ?: return
        val result = state.submittedResults[exercise.id] ?: return
        val apiKey = secureApiKeyStore.getApiKey()

        val expectedAnswer = when (exercise.exerciseType) {
            GrammarExerciseType.MCQ -> exercise.options.getOrNull(exercise.correctIndex).orEmpty()
            GrammarExerciseType.FILL_BLANK -> exercise.acceptedAnswers.firstOrNull().orEmpty()
            GrammarExerciseType.WORD_ORDER -> exercise.correctSentence
        }

        _uiState.update {
            it.copy(
                aiExplanations = it.aiExplanations + (exercise.id to AiExplanationState(isLoading = true))
            )
        }

        viewModelScope.launch {
            val outcome = geminiGrammarTutorService.explainAnswerWithAi(
                topicTitle = topic.titleVi,
                questionPrompt = exercise.prompt,
                userAnswer = result.userAnswerText,
                correctAnswer = expectedAnswer,
                baseExplanationVi = exercise.explanationVi,
                apiKey = apiKey,
                model = currentGeminiModel
            )
            _uiState.update { cur ->
                val nextEntry = when (outcome) {
                    is GrammarAiExplainOutcome.Success -> AiExplanationState(
                        isLoading = false,
                        explanationVi = outcome.explanationVi,
                        memoryTipVi = outcome.memoryTipVi
                    )
                    is GrammarAiExplainOutcome.Unavailable -> AiExplanationState(
                        isLoading = false,
                        errorVi = outcome.reasonVi
                    )
                }
                cur.copy(aiExplanations = cur.aiExplanations + (exercise.id to nextEntry))
            }
        }
    }

    fun generateExtraExercisesWithAi() {
        val state = _uiState.value
        val topic = state.activeTopic ?: return
        if (state.isGeneratingExtra) return

        val apiKey = secureApiKeyStore.getApiKey()
        _uiState.update { it.copy(isGeneratingExtra = true, generateErrorVi = null) }

        viewModelScope.launch {
            val outcome = geminiGrammarTutorService.generateExtraExercisesWithAi(
                topicTitle = topic.titleVi,
                formulasSummary = topic.formulas.joinToString("; "),
                levelBadge = topic.levelBadge,
                apiKey = apiKey,
                model = currentGeminiModel
            )
            _uiState.update { cur ->
                when (outcome) {
                    is GrammarAiGenerateOutcome.Success -> cur.copy(
                        isGeneratingExtra = false,
                        extraExercises = cur.extraExercises + outcome.exercises,
                        generateErrorVi = null
                    )
                    is GrammarAiGenerateOutcome.Unavailable -> cur.copy(
                        isGeneratingExtra = false,
                        generateErrorVi = outcome.reasonVi
                    )
                }
            }
        }
    }

    private fun persistTopicProgressIfNeeded() {
        val state = _uiState.value
        val topic = state.activeTopic ?: return
        val allExercises = state.allActiveExercises
        val total = allExercises.size.coerceAtLeast(1)
        val answered = state.submittedResults.size
        val correct = state.submittedResults.values.count { it.isCorrect }
        val scorePercent = (correct * 100) / total
        val finishedAllBase = topic.exercises.all { it.id in state.submittedResults }

        viewModelScope.launch {
            val existing = skillProgressDao.getGrammarProgress(topic.id)
            val updated = GrammarProgressEntity(
                topicId = topic.id,
                correctCount = maxOf(existing?.correctCount ?: 0, correct),
                totalExercises = total,
                bestScorePercent = maxOf(existing?.bestScorePercent ?: 0, scorePercent),
                isCompleted = (existing?.isCompleted == true) || finishedAllBase,
                updatedAt = System.currentTimeMillis()
            )
            skillProgressDao.upsertGrammarProgress(updated)

            if (finishedAllBase && topic.id !in state.sessionAwardedTopicIds) {
                _uiState.update { cur ->
                    cur.copy(sessionAwardedTopicIds = cur.sessionAwardedTopicIds + topic.id)
                }
                learningProgressRepository.recordGrammarCompleted(
                    correctCount = correct,
                    totalCount = answered.coerceAtLeast(1)
                )
            }
        }
    }

    fun stopAudioOnExit() {
        ttsManager.stop()
    }

    override fun onCleared() {
        ttsManager.stop()
        super.onCleared()
    }

    companion object {
        internal fun normalizeGrammarText(raw: String): String {
            return raw.trim()
                .replace('’', '\'')
                .replace(Regex("\\s+"), " ")
                .lowercase()
        }

        internal fun normalizeGrammarSentence(raw: String): String {
            return raw.trim()
                .replace('’', '\'')
                .replace(Regex("[.!?]+$"), "")
                .replace(Regex("\\s+"), " ")
                .lowercase()
        }
    }
}
