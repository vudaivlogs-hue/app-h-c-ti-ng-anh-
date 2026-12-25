package com.enziidict.app.feature.listening

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.DetailedPronunciationResult
import com.enziidict.app.core.audio.DeviceTtsVoice
import com.enziidict.app.core.audio.PronunciationScorer
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.DictionaryRepository
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.core.model.DictionaryEntry
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.data.local.dao.SkillProgressDao
import com.enziidict.app.data.local.dao.WordFolderWithCount
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WordLookupSheetState(
    val queriedWord: String,
    val isLoading: Boolean = false,
    val primaryEntry: DictionaryEntry? = null,
    val relatedEntries: List<DictionaryEntry> = emptyList(),
    val selectedFolderName: String = WordFolders.DEFAULT,
    val savedMessage: String? = null
)

data class ListeningUiState(
    val isLoading: Boolean = true,
    val lessons: List<ListeningLesson> = emptyList(),
    val selectedLevel: ListeningLevelGroup = ListeningLevelGroup.ALL,
    val selectedPackLevel: VocabPackLevel? = null,
    val progressByLessonId: Map<String, ListeningProgressEntity> = emptyMap(),
    val activeLesson: ListeningLesson? = null,
    val activeMode: ListeningMode = ListeningMode.COMPREHENSION,
    val currentLineIndex: Int = 0,
    val isPlaying: Boolean = false,
    val speechRate: Float = 1.0f,
    val fallbackAccent: TtsAccent = TtsAccent.US,
    val availableVoices: List<DeviceTtsVoice> = emptyList(),
    val selectedVoiceName: String? = null,
    val showTranscript: Boolean = false,
    val showVietnameseTranslation: Boolean = true,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val comprehensionSubmitted: Boolean = false,
    val comprehensionScorePercent: Int? = null,
    val dictationInputs: Map<Int, String> = emptyMap(),
    val dictationResults: Map<Int, DetailedPronunciationResult> = emptyMap(),
    val showDictationAnswerForLine: Set<Int> = emptySet(),
    val folders: List<WordFolderWithCount> = emptyList(),
    val lookupSheet: WordLookupSheetState? = null,
    val statusBanner: String? = null
) {
    val filteredLessons: List<ListeningLesson>
        get() = when {
            selectedPackLevel != null -> lessons.filter { it.resolvedLevel == selectedPackLevel }
            selectedLevel == ListeningLevelGroup.ALL -> lessons
            else -> lessons.filter { it.levelGroup == selectedLevel.code }
        }

    val lessonsByLevel: Map<VocabPackLevel, List<ListeningLesson>>
        get() = VocabPackLevel.entries.associateWith { lvl ->
            lessons.filter { it.resolvedLevel == lvl }
        }

    val completedCount: Int
        get() = lessons.count { lesson ->
            val p = progressByLessonId[lesson.id]
            p?.completedComprehension == true || p?.completedDictation == true
        }
}

@HiltViewModel
class ListeningViewModel @Inject constructor(
    private val listeningRepository: ListeningRepository,
    private val skillProgressDao: SkillProgressDao,
    private val ttsManager: TtsManager,
    private val dictionaryRepository: DictionaryRepository,
    private val learningProgressRepository: LearningProgressRepository,
    private val mistakeRepository: MistakeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListeningUiState())
    val uiState: StateFlow<ListeningUiState> = _uiState.asStateFlow()

    private var playbackGeneration = 0L

    init {
        viewModelScope.launch {
            val loaded = listeningRepository.getLessons()
            _uiState.update { it.copy(isLoading = false, lessons = loaded) }
        }
        viewModelScope.launch {
            skillProgressDao.observeAllListeningProgress().collect { list ->
                _uiState.update { it.copy(progressByLessonId = list.associateBy { p -> p.lessonId }) }
            }
        }
        viewModelScope.launch {
            dictionaryRepository.observeFoldersWithCounts().collect { folders ->
                _uiState.update { it.copy(folders = folders) }
            }
        }
        refreshAvailableVoices()
    }

    fun refreshAvailableVoices() {
        ttsManager.getAvailableEnglishVoices { voices ->
            _uiState.update { it.copy(availableVoices = voices) }
        }
    }

    fun selectLevelFilter(level: ListeningLevelGroup) {
        _uiState.update { it.copy(selectedLevel = level) }
    }

    fun openLevel(level: VocabPackLevel) {
        _uiState.update { it.copy(selectedPackLevel = level, statusBanner = null) }
    }

    fun closeLevel() {
        _uiState.update { it.copy(selectedPackLevel = null, statusBanner = null) }
    }

    fun openLesson(lesson: ListeningLesson) {
        stopPlaybackInternal()
        _uiState.update {
            it.copy(
                activeLesson = lesson,
                activeMode = ListeningMode.COMPREHENSION,
                currentLineIndex = 0,
                isPlaying = false,
                showTranscript = false,
                selectedAnswers = emptyMap(),
                comprehensionSubmitted = false,
                comprehensionScorePercent = null,
                dictationInputs = emptyMap(),
                dictationResults = emptyMap(),
                showDictationAnswerForLine = emptySet(),
                lookupSheet = null,
                statusBanner = null
            )
        }
        if (_uiState.value.availableVoices.isEmpty()) {
            refreshAvailableVoices()
        }
    }

    fun closeLesson() {
        stopPlaybackInternal()
        _uiState.update { it.copy(activeLesson = null, lookupSheet = null, statusBanner = null) }
    }

    fun switchMode(mode: ListeningMode) {
        stopPlaybackInternal()
        _uiState.update {
            it.copy(
                activeMode = mode,
                currentLineIndex = 0,
                isPlaying = false,
                statusBanner = null
            )
        }
    }

    fun toggleTranscript() {
        _uiState.update { it.copy(showTranscript = !it.showTranscript) }
    }

    fun toggleVietnameseTranslation() {
        _uiState.update { it.copy(showVietnameseTranslation = !it.showVietnameseTranslation) }
    }

    fun setSpeechRate(rate: Float) {
        val wasPlaying = _uiState.value.isPlaying
        _uiState.update { it.copy(speechRate = rate) }
        if (wasPlaying) {
            playFromLine(_uiState.value.currentLineIndex, continuous = _uiState.value.activeMode == ListeningMode.COMPREHENSION)
        }
    }

    fun selectVoice(voiceName: String?, accent: TtsAccent) {
        val wasPlaying = _uiState.value.isPlaying
        _uiState.update {
            it.copy(
                selectedVoiceName = voiceName,
                fallbackAccent = accent
            )
        }
        if (wasPlaying) {
            playFromLine(_uiState.value.currentLineIndex, continuous = _uiState.value.activeMode == ListeningMode.COMPREHENSION)
        }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        if (lesson.lines.isEmpty()) return

        if (state.isPlaying) {
            stopPlaybackInternal()
        } else {
            val startIndex = state.currentLineIndex.coerceIn(0, lesson.lines.lastIndex)
            playFromLine(
                index = startIndex,
                continuous = state.activeMode == ListeningMode.COMPREHENSION
            )
        }
    }

    fun rewindFiveSecondsOrPrevious() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        if (lesson.lines.isEmpty()) return
        val targetIndex = if (state.currentLineIndex > 0) state.currentLineIndex - 1 else 0
        playFromLine(
            index = targetIndex,
            continuous = state.activeMode == ListeningMode.COMPREHENSION
        )
    }

    fun replayCurrentSentence() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        if (lesson.lines.isEmpty()) return
        playFromLine(
            index = state.currentLineIndex.coerceIn(0, lesson.lines.lastIndex),
            continuous = false
        )
    }

    fun playSpecificLine(index: Int) {
        val lesson = _uiState.value.activeLesson ?: return
        if (index !in lesson.lines.indices) return
        playFromLine(index = index, continuous = false)
    }

    fun selectDictationLine(index: Int) {
        val lesson = _uiState.value.activeLesson ?: return
        if (index !in lesson.lines.indices) return
        stopPlaybackInternal()
        _uiState.update { it.copy(currentLineIndex = index) }
    }

    private fun playFromLine(index: Int, continuous: Boolean) {
        val lesson = _uiState.value.activeLesson ?: return
        if (index !in lesson.lines.indices) {
            stopPlaybackInternal()
            return
        }
        val gen = ++playbackGeneration
        _uiState.update { it.copy(currentLineIndex = index, isPlaying = true, statusBanner = null) }

        val snapshot = _uiState.value
        ttsManager.speak(
            text = lesson.lines[index].textEn,
            accent = snapshot.fallbackAccent,
            speechRate = snapshot.speechRate,
            voiceName = snapshot.selectedVoiceName,
            onDone = {
                if (gen != playbackGeneration) return@speak
                val nextIndex = index + 1
                if (continuous && nextIndex < lesson.lines.size) {
                    playFromLine(nextIndex, continuous = true)
                } else {
                    _uiState.update { it.copy(isPlaying = false) }
                }
            },
            onError = { msg ->
                if (gen != playbackGeneration) return@speak
                _uiState.update { it.copy(isPlaying = false, statusBanner = msg) }
            }
        )
    }

    private fun stopPlaybackInternal() {
        playbackGeneration++
        ttsManager.stop()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun selectComprehensionOption(questionId: String, optionIndex: Int) {
        if (_uiState.value.comprehensionSubmitted) return
        _uiState.update { state ->
            state.copy(selectedAnswers = state.selectedAnswers + (questionId to optionIndex))
        }
    }

    fun submitComprehension() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        if (lesson.questions.isEmpty()) return

        val correctCount = lesson.questions.count { q ->
            state.selectedAnswers[q.id] == q.correctIndex
        }
        val scorePercent = (correctCount * 100) / lesson.questions.size

        _uiState.update {
            it.copy(
                comprehensionSubmitted = true,
                comprehensionScorePercent = scorePercent,
                statusBanner = "Đã chấm Nghe hiểu: $correctCount/${lesson.questions.size} câu ($scorePercent%)."
            )
        }

        viewModelScope.launch {
            lesson.questions.forEach { q ->
                val chosenIdx = state.selectedAnswers[q.id]
                if (chosenIdx != q.correctIndex) {
                    mistakeRepository.recordMistake(
                        sourceSkill = MistakeSourceSkill.LISTENING,
                        promptText = "[${lesson.titleVi}] ${q.promptEn}",
                        expectedAnswer = q.options.getOrNull(q.correctIndex).orEmpty(),
                        userAnswer = chosenIdx?.let { q.options.getOrNull(it) }.orEmpty(),
                        explanationVi = q.explanationVi,
                        customKey = "LISTENING:${lesson.id}:${q.id}"
                    )
                }
            }
            val existing = skillProgressDao.getListeningProgress(lesson.id)
            val updated = ListeningProgressEntity(
                lessonId = lesson.id,
                comprehensionBestScore = maxOf(existing?.comprehensionBestScore ?: 0, scorePercent),
                dictationBestScore = existing?.dictationBestScore ?: 0,
                completedComprehension = true,
                completedDictation = existing?.completedDictation ?: false,
                updatedAt = System.currentTimeMillis()
            )
            skillProgressDao.upsertListeningProgress(updated)
            learningProgressRepository.recordListeningCompleted(
                scorePercent = scorePercent,
                isDictation = false
            )
        }
    }

    fun resetComprehension() {
        _uiState.update {
            it.copy(
                selectedAnswers = emptyMap(),
                comprehensionSubmitted = false,
                comprehensionScorePercent = null,
                statusBanner = null
            )
        }
    }

    fun updateDictationInput(lineIndex: Int, text: String) {
        _uiState.update { state ->
            state.copy(dictationInputs = state.dictationInputs + (lineIndex to text))
        }
    }

    fun toggleRevealDictationLine(lineIndex: Int) {
        _uiState.update { state ->
            val next = if (lineIndex in state.showDictationAnswerForLine) {
                state.showDictationAnswerForLine - lineIndex
            } else {
                state.showDictationAnswerForLine + lineIndex
            }
            state.copy(showDictationAnswerForLine = next)
        }
    }

    fun checkCurrentDictation() {
        val state = _uiState.value
        val lesson = state.activeLesson ?: return
        val idx = state.currentLineIndex.coerceIn(0, lesson.lines.lastIndex)
        val expected = lesson.lines[idx].textEn
        val typed = state.dictationInputs[idx].orEmpty().trim()
        if (typed.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "Hãy nhập câu bạn nghe được trước khi kiểm tra.") }
            return
        }

        val detailed = PronunciationScorer.evaluateDetailed(
            expectedSentence = expected,
            spokenTranscript = typed
        )
        val updatedResults = state.dictationResults + (idx to detailed)
        val averageScore = if (updatedResults.isEmpty()) 0 else {
            updatedResults.values.sumOf { it.scorePercent } / updatedResults.size
        }
        val allChecked = updatedResults.size >= lesson.lines.size

        _uiState.update {
            it.copy(
                dictationResults = updatedResults,
                statusBanner = "Câu ${idx + 1}: khớp ${detailed.scorePercent}%."
            )
        }

        viewModelScope.launch {
            if (detailed.scorePercent < 75) {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.LISTENING,
                    promptText = "[Chính tả] ${lesson.titleVi} — Câu ${idx + 1}",
                    expectedAnswer = expected,
                    userAnswer = typed,
                    explanationVi = lesson.lines[idx].textVi,
                    customKey = "LISTENING_DICT:${lesson.id}:$idx"
                )
            }
            val existing = skillProgressDao.getListeningProgress(lesson.id)
            val prevCompletedDictation = existing?.completedDictation ?: false
            val updated = ListeningProgressEntity(
                lessonId = lesson.id,
                comprehensionBestScore = existing?.comprehensionBestScore ?: 0,
                dictationBestScore = maxOf(existing?.dictationBestScore ?: 0, averageScore),
                completedComprehension = existing?.completedComprehension ?: false,
                completedDictation = prevCompletedDictation || allChecked,
                updatedAt = System.currentTimeMillis()
            )
            skillProgressDao.upsertListeningProgress(updated)
            if (allChecked && !prevCompletedDictation) {
                learningProgressRepository.recordListeningCompleted(
                    scorePercent = averageScore,
                    isDictation = true
                )
            }
        }
    }

    fun lookupWord(rawToken: String) {
        val cleaned = ListeningTranscriptHelper.extractLookupWord(rawToken)
        if (cleaned.isEmpty()) return

        _uiState.update {
            it.copy(
                lookupSheet = WordLookupSheetState(
                    queriedWord = cleaned,
                    isLoading = true
                )
            )
        }

        viewModelScope.launch {
            val matches = runCatching { dictionaryRepository.search(cleaned, limit = 8) }
                .getOrDefault(emptyList())
            val exact = matches.firstOrNull { it.word.equals(cleaned, ignoreCase = true) }
                ?: matches.firstOrNull()
            _uiState.update { state ->
                val current = state.lookupSheet ?: return@update state
                if (current.queriedWord != cleaned) return@update state
                state.copy(
                    lookupSheet = current.copy(
                        isLoading = false,
                        primaryEntry = exact,
                        relatedEntries = matches.filter { it.id != exact?.id }.take(3)
                    )
                )
            }
        }
    }

    fun dismissLookupSheet() {
        _uiState.update { it.copy(lookupSheet = null) }
    }

    fun playLookupWord(word: String, accent: TtsAccent) {
        ttsManager.speak(text = word, accent = accent, speechRate = 0.95f)
    }

    fun selectLookupFolder(folderName: String) {
        _uiState.update { state ->
            val current = state.lookupSheet ?: return@update state
            state.copy(lookupSheet = current.copy(selectedFolderName = folderName, savedMessage = null))
        }
    }

    fun saveLookupWordToFlashcard(entry: DictionaryEntry, folderId: Long?, folderName: String) {
        viewModelScope.launch {
            val saved = if (folderId != null && folderId > 0L) {
                dictionaryRepository.saveToFolderById(entry.id, folderId)
            } else {
                dictionaryRepository.saveToFolder(entry.id, folderName)
            }
            if (saved) {
                learningProgressRepository.recordWordSaved()
            }
            _uiState.update { state ->
                val current = state.lookupSheet ?: return@update state
                state.copy(
                    lookupSheet = current.copy(
                        selectedFolderName = folderName,
                        savedMessage = if (saved) {
                            "Đã lưu \"${entry.word}\" vào thư mục $folderName"
                        } else {
                            "Không thể lưu từ này lúc này."
                        }
                    )
                )
            }
        }
    }

    fun dismissStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun stopAudioOnExit() {
        stopPlaybackInternal()
    }

    override fun onCleared() {
        stopPlaybackInternal()
        super.onCleared()
    }
}
