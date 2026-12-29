package com.enziidict.app.feature.srs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.DictionaryRepository
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.core.database.VocabImageCatalog
import com.enziidict.app.core.database.VocabPackSeeder
import com.enziidict.app.core.database.VocabVisualMeta
import com.enziidict.app.core.model.CollocationItem
import com.enziidict.app.core.model.ExampleItem
import com.enziidict.app.core.model.ReviewGrade
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.core.network.VocabImageResolver
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.SavedWordWithEntry
import com.enziidict.app.data.local.dao.WordFolderDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject
import kotlin.math.roundToInt

data class WordFolderUi(
    val id: Long,
    val name: String,
    val colorHex: String,
    val iconName: String = "folder",
    val totalCount: Int,
    val dueCount: Int,
    val masteredCount: Int = 0,
    val isDefault: Boolean,
    val isPreset: Boolean,
    val isBuiltIn: Boolean = false,
    val cefrLevel: String? = null,
    val topicKey: String? = null
)

data class VocabLevelGroupUi(
    val level: VocabPackLevel,
    val topics: List<WordFolderUi>,
    val expectedTopicCount: Int,
    val totalCount: Int,
    val masteredCount: Int,
    val dueCount: Int
) {
    val displayTopicCount: Int get() = maxOf(topics.size, expectedTopicCount)
}

data class FlashcardCardUi(
    val item: SavedWordWithEntry,
    val examples: List<ExampleItem>,
    val collocations: List<CollocationItem>,
    val synonyms: List<String>,
    val intervalPreviews: Map<ReviewGrade, String>,
    val visualMeta: VocabVisualMeta? = null,
    val displayLevel: String? = null,
    val resolvedImageUrl: String? = null,
    val isResolvingImage: Boolean = false
)

data class SrsSessionRecapUi(
    val reviewedCount: Int,
    val accurateCount: Int,
    val accuracyPercent: Int,
    val xpEarned: Int,
    val streakAfter: Int,
    val streakIncreased: Boolean,
    val freezeUsedCount: Int,
    val goalJustCompleted: Boolean,
    val levelCode: String? = null
)

data class SrsUiState(
    val personalFolders: List<WordFolderUi> = emptyList(),
    val selectedFolderId: Long? = null,
    val personalTotalCards: Int = 0,
    val personalDueCount: Int = 0,
    val levelGroups: List<VocabLevelGroupUi> = emptyList(),
    val expandedLevelCode: String? = null,
    val loadingLevelCode: String? = null,
    val showFlashcardImages: Boolean = true,
    val flashcardImageOnFront: Boolean = true,
    val totalCards: Int = 0,
    val dueCount: Int = 0,
    val builtInTotalCards: Int = 0,
    val builtInMasteredCards: Int = 0,
    val activeReviewTitle: String? = null,
    val activeReviewLevel: String? = null,
    val currentCard: FlashcardCardUi? = null,
    val isFlipped: Boolean = false,
    val sessionTotal: Int = 0,
    val reviewedCount: Int = 0,
    val sessionCompleted: Boolean = false,
    val sessionRecap: SrsSessionRecapUi? = null,
    val recallMode: FlashcardRecallMode = FlashcardRecallMode.TYPE_ENGLISH,
    val recallInput: String = "",
    val recallSubmitted: Boolean = false,
    val recallWasCorrect: Boolean? = null,
    val statusMessage: String? = null
)

private data class RecallDraftState(
    val mode: FlashcardRecallMode = FlashcardRecallMode.TYPE_ENGLISH,
    val input: String = "",
    val submitted: Boolean = false,
    val wasCorrect: Boolean? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SrsViewModel @Inject constructor(
    private val wordFolderDao: WordFolderDao,
    private val savedWordDao: SavedWordDao,
    private val dictionaryRepository: DictionaryRepository,
    private val progressRepository: LearningProgressRepository,
    private val mistakeRepository: MistakeRepository,
    private val vocabPackSeeder: VocabPackSeeder,
    private val vocabImageCatalog: VocabImageCatalog,
    private val vocabImageResolver: VocabImageResolver,
    private val settingsDataStore: SettingsDataStore,
    private val ttsManager: TtsManager,
    private val json: Json
) : ViewModel() {

    private val refreshTick = MutableStateFlow(System.currentTimeMillis())
    private val selectedFolderIdFlow = MutableStateFlow<Long?>(null)
    private val expandedLevelCodeFlow = MutableStateFlow<String?>(null)
    private val loadingLevelCodeFlow = MutableStateFlow<String?>(null)
    private val reviewQueueFlow = MutableStateFlow<List<SavedWordWithEntry>>(emptyList())
    private val activeReviewTitleFlow = MutableStateFlow<String?>(null)
    private val activeReviewLevelFlow = MutableStateFlow<String?>(null)
    private val activeReviewTopicKeyFlow = MutableStateFlow<String?>(null)
    private val isFlippedFlow = MutableStateFlow(false)
    private val sessionTotalFlow = MutableStateFlow(0)
    private val reviewedCountFlow = MutableStateFlow(0)
    private val sessionCompletedFlow = MutableStateFlow(false)
    private val sessionRecapFlow = MutableStateFlow<SrsSessionRecapUi?>(null)
    private val recallStateFlow = MutableStateFlow(RecallDraftState())
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private val resolvedImageUrlsFlow = MutableStateFlow<Map<Long, String?>>(emptyMap())
    private val resolvingEntryIdsFlow = MutableStateFlow<Set<Long>>(emptySet())

    @Volatile
    private var showImagesEnabledSnapshot: Boolean = true

    private val imageSettingsFlow = settingsDataStore.settingsFlow
        .map { it.showFlashcardImages to it.flashcardImageOnFront }
        .distinctUntilChanged()

    private var sessionAccurateCount = 0
    private var sessionXpEarned = 0
    private var sessionStreakAfter = 0
    private var sessionStreakIncreased = false
    private var sessionFreezeUsed = 0
    private var sessionGoalJustCompleted = false

    init {
        viewModelScope.launch {
            imageSettingsFlow.collect { (showImages, _) ->
                showImagesEnabledSnapshot = showImages
            }
        }
        viewModelScope.launch {
            vocabImageCatalog.ensureLoaded()
            refreshTick.value = System.currentTimeMillis()
            runCatching { vocabPackSeeder.seedCoreIfNeeded() }
            refreshTick.value = System.currentTimeMillis()
        }
    }

    private val foldersFlow = refreshTick.flatMapLatest { now ->
        wordFolderDao.observeFoldersWithCounts(now + 60_000L)
    }.map { list ->
        list.map { item ->
            WordFolderUi(
                id = item.folder.id,
                name = item.folder.name,
                colorHex = item.folder.colorHex,
                iconName = item.folder.iconName,
                totalCount = item.wordCount,
                dueCount = item.dueCount,
                masteredCount = item.masteredCount,
                isDefault = item.folder.name == WordFolders.DEFAULT,
                isPreset = item.folder.name in WordFolders.PRESETS,
                isBuiltIn = item.folder.isBuiltIn,
                cefrLevel = item.folder.cefrLevel,
                topicKey = item.folder.topicKey
            )
        }
    }

    private val totalDueFlow = refreshTick.flatMapLatest { now ->
        savedWordDao.observeDueCount(now + 60_000L)
    }

    val uiState: StateFlow<SrsUiState> = combine(
        foldersFlow,
        savedWordDao.observeTotalCount(),
        totalDueFlow,
        selectedFolderIdFlow,
        reviewQueueFlow,
        activeReviewTitleFlow,
        isFlippedFlow,
        sessionTotalFlow,
        reviewedCountFlow,
        sessionCompletedFlow,
        sessionRecapFlow,
        statusMessageFlow,
        expandedLevelCodeFlow,
        loadingLevelCodeFlow,
        activeReviewLevelFlow,
        activeReviewTopicKeyFlow,
        resolvedImageUrlsFlow,
        resolvingEntryIdsFlow,
        imageSettingsFlow,
        recallStateFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val folders = values[0] as List<WordFolderUi>
        val total = values[1] as Int
        val due = values[2] as Int
        val selectedFolderId = values[3] as Long?
        @Suppress("UNCHECKED_CAST")
        val queue = values[4] as List<SavedWordWithEntry>
        val reviewTitle = values[5] as String?
        val isFlipped = values[6] as Boolean
        val sessionTotal = values[7] as Int
        val reviewedCount = values[8] as Int
        val sessionCompleted = values[9] as Boolean
        val sessionRecap = values[10] as SrsSessionRecapUi?
        val statusMsg = values[11] as String?
        val expandedLevel = values[12] as String?
        val loadingLevel = values[13] as String?
        val activeReviewLevel = values[14] as String?
        val activeReviewTopicKey = values[15] as String?
        @Suppress("UNCHECKED_CAST")
        val resolvedImages = values[16] as Map<Long, String?>
        @Suppress("UNCHECKED_CAST")
        val resolvingIds = values[17] as Set<Long>
        @Suppress("UNCHECKED_CAST")
        val imagePrefs = values[18] as Pair<Boolean, Boolean>
        val recallState = values[19] as RecallDraftState

        val personalFolders = folders.filter { !it.isBuiltIn }
        val builtInFolders = folders.filter { it.isBuiltIn }
        val levelGroups = VocabPackLevel.entries.map { level ->
            val topics = builtInFolders
                .filter { it.cefrLevel.equals(level.code, ignoreCase = true) }
                .sortedBy { it.id }
            val manifest = vocabImageCatalog.getLevelManifest(level.code)
            val seededCount = topics.sumOf { it.totalCount }
            VocabLevelGroupUi(
                level = level,
                topics = topics,
                expectedTopicCount = manifest?.topicCount ?: topics.size,
                totalCount = maxOf(seededCount, manifest?.wordCount ?: 0),
                masteredCount = topics.sumOf { it.masteredCount },
                dueCount = topics.sumOf { it.dueCount }
            )
        }

        val head = queue.firstOrNull()
        val cardUi = head?.let {
            toFlashcardCardUi(
                item = it,
                activeLevel = activeReviewLevel,
                activeTopicKey = activeReviewTopicKey,
                resolvedImages = resolvedImages,
                resolvingIds = resolvingIds
            )
        }

        SrsUiState(
            personalFolders = personalFolders,
            selectedFolderId = selectedFolderId,
            personalTotalCards = personalFolders.sumOf { it.totalCount },
            personalDueCount = personalFolders.sumOf { it.dueCount },
            levelGroups = levelGroups,
            expandedLevelCode = expandedLevel,
            loadingLevelCode = loadingLevel,
            showFlashcardImages = imagePrefs.first,
            flashcardImageOnFront = imagePrefs.second,
            totalCards = total,
            dueCount = due,
            builtInTotalCards = levelGroups.sumOf { it.totalCount },
            builtInMasteredCards = levelGroups.sumOf { it.masteredCount },
            activeReviewTitle = reviewTitle,
            activeReviewLevel = activeReviewLevel,
            currentCard = cardUi,
            isFlipped = isFlipped,
            sessionTotal = sessionTotal,
            reviewedCount = reviewedCount,
            sessionCompleted = sessionCompleted,
            sessionRecap = sessionRecap,
            recallMode = recallState.mode,
            recallInput = recallState.input,
            recallSubmitted = recallState.submitted,
            recallWasCorrect = recallState.wasCorrect,
            statusMessage = statusMsg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SrsUiState())

    fun selectFolderFilter(folderId: Long?) {
        selectedFolderIdFlow.value = folderId
        statusMessageFlow.value = null
    }

    fun startReviewSession(folderId: Long? = selectedFolderIdFlow.value) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            refreshTick.value = now
            vocabImageCatalog.ensureLoaded()
            val folder = folderId?.let { wordFolderDao.findById(it) }
            val cards = if (folder == null) {
                savedWordDao.getDueWords(now + 60_000L, limit = 30)
            } else {
                val due = savedWordDao.getDueWordsByFolderId(folder.id, now + 60_000L, limit = 30)
                due.ifEmpty { savedWordDao.getAllWordsByFolderId(folder.id, limit = 30) }
            }

            if (cards.isEmpty()) {
                statusMessageFlow.value = if (folder == null) {
                    "Không còn thẻ nào đến hạn ôn tập lúc này."
                } else {
                    "Thư mục \"${folder.name}\" chưa có từ vựng nào."
                }
                return@launch
            }
            launchSession(
                title = folder?.name ?: "Ôn tập đến hạn",
                cards = cards,
                levelCode = folder?.cefrLevel,
                topicKey = folder?.topicKey
            )
        }
    }

    fun createCustomFolder(rawName: String, colorHex: String = "#0F766E") {
        val cleaned = rawName.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val created = dictionaryRepository.createFolder(cleaned, colorHex = colorHex)
            if (created != null) {
                selectedFolderIdFlow.value = created.id
                refreshTick.value = System.currentTimeMillis()
                statusMessageFlow.value = "Đã tạo thư mục \"${created.name}\""
            }
        }
    }

    fun renameCustomFolder(folderId: Long, rawNewName: String) {
        val cleaned = rawNewName.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val ok = dictionaryRepository.renameFolder(folderId, cleaned)
            refreshTick.value = System.currentTimeMillis()
            statusMessageFlow.value = if (ok) {
                "Đã đổi tên thư mục thành \"$cleaned\""
            } else {
                "Không thể đổi tên thư mục (tên trùng hoặc thư mục mặc định)."
            }
        }
    }

    fun deleteCustomFolder(folderId: Long, folderName: String) {
        viewModelScope.launch {
            val deleted = dictionaryRepository.deleteFolder(folderId)
            if (deleted) {
                if (selectedFolderIdFlow.value == folderId) {
                    selectedFolderIdFlow.value = null
                }
                refreshTick.value = System.currentTimeMillis()
                statusMessageFlow.value = "Đã xóa thư mục \"$folderName\""
            }
        }
    }

    fun closeLevelGroup() {
        expandedLevelCodeFlow.value = null
        statusMessageFlow.value = null
    }

    fun toggleExpandLevelGroup(levelCode: String) {
        val normalized = levelCode.trim().uppercase()
        val nextExpanded = if (expandedLevelCodeFlow.value == normalized) null else normalized
        expandedLevelCodeFlow.value = nextExpanded
        statusMessageFlow.value = null

        if (nextExpanded != null) {
            val currentGroup = uiState.value.levelGroups.firstOrNull { it.level.code == nextExpanded }
            val seededWordCount = currentGroup?.topics?.sumOf { it.totalCount } ?: 0
            val needsLazySeed = currentGroup == null ||
                currentGroup.topics.size < currentGroup.expectedTopicCount ||
                seededWordCount < currentGroup.totalCount
            if (needsLazySeed) {
                viewModelScope.launch {
                    loadingLevelCodeFlow.value = nextExpanded
                    try {
                        vocabImageCatalog.ensureLoaded()
                        runCatching { vocabPackSeeder.seedForLevelIfNeeded(nextExpanded) }
                        refreshTick.value = System.currentTimeMillis()
                    } finally {
                        if (loadingLevelCodeFlow.value == nextExpanded) {
                            loadingLevelCodeFlow.value = null
                        }
                    }
                }
            }
        }
    }

    fun startLevelGroupStudy(level: VocabPackLevel) {
        viewModelScope.launch {
            loadingLevelCodeFlow.value = level.code
            try {
                val now = System.currentTimeMillis()
                vocabImageCatalog.ensureLoaded()
                runCatching { vocabPackSeeder.seedForLevelIfNeeded(level.code) }
                refreshTick.value = now

                val dueCards = savedWordDao.getDueWordsByCefrLevel(
                    cefrLevel = level.code,
                    nowMillis = now + 60_000L,
                    limit = 200
                )
                val cardsToStudy = if (dueCards.isNotEmpty()) {
                    dueCards
                } else {
                    savedWordDao.getAllWordsByCefrLevel(
                        cefrLevel = level.code,
                        limit = 200
                    )
                }

                if (cardsToStudy.isEmpty()) {
                    statusMessageFlow.value = "Đang nạp bộ từ nhóm ${level.code}, vui lòng thử lại sau giây lát."
                    return@launch
                }

                launchSession(
                    title = level.groupTitleVi,
                    cards = cardsToStudy,
                    levelCode = level.code,
                    topicKey = null
                )
            } finally {
                if (loadingLevelCodeFlow.value == level.code) {
                    loadingLevelCodeFlow.value = null
                }
            }
        }
    }

    fun startBuiltInTopicStudy(folderId: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            refreshTick.value = now
            vocabImageCatalog.ensureLoaded()
            val folder = wordFolderDao.findById(folderId) ?: return@launch
            val dueCards = savedWordDao.getDueWordsByFolderId(folder.id, now + 60_000L, limit = 30)
            val cardsToStudy = if (dueCards.isNotEmpty()) {
                dueCards
            } else {
                savedWordDao.getAllWordsByFolderId(folder.id, limit = 30)
            }
            if (cardsToStudy.isEmpty()) {
                statusMessageFlow.value = "Đang nạp bộ từ \"${folder.name}\", vui lòng thử lại sau giây lát."
                return@launch
            }
            launchSession(
                title = folder.name,
                cards = cardsToStudy,
                levelCode = folder.cefrLevel,
                topicKey = folder.topicKey
            )
        }
    }

    fun toggleShowFlashcardImages(enabled: Boolean) {
        showImagesEnabledSnapshot = enabled
        viewModelScope.launch {
            settingsDataStore.saveShowFlashcardImages(enabled)
            if (enabled) {
                vocabImageCatalog.ensureLoaded()
                ensureImageResolvedForQueue(reviewQueueFlow.value, activeReviewTopicKeyFlow.value)
            }
        }
    }

    fun toggleFlashcardImageOnFront(onFront: Boolean) {
        viewModelScope.launch {
            settingsDataStore.saveFlashcardImageOnFront(onFront)
        }
    }

    private fun launchSession(
        title: String,
        cards: List<SavedWordWithEntry>,
        levelCode: String? = null,
        topicKey: String? = null
    ) {
        sessionAccurateCount = 0
        sessionXpEarned = 0
        sessionStreakAfter = 0
        sessionStreakIncreased = false
        sessionFreezeUsed = 0
        sessionGoalJustCompleted = false

        activeReviewTitleFlow.value = title
        activeReviewLevelFlow.value = levelCode
        activeReviewTopicKeyFlow.value = topicKey
        reviewQueueFlow.value = cards
        sessionTotalFlow.value = cards.size
        reviewedCountFlow.value = 0
        sessionCompletedFlow.value = false
        sessionRecapFlow.value = null
        isFlippedFlow.value = false
        recallStateFlow.value = RecallDraftState(mode = randomRecallMode())
        statusMessageFlow.value = null

        if (showImagesEnabledSnapshot) {
            ensureImageResolvedForQueue(cards, topicKey)
        }
    }

    fun exitReviewSession() {
        reviewQueueFlow.value = emptyList()
        activeReviewTitleFlow.value = null
        activeReviewLevelFlow.value = null
        activeReviewTopicKeyFlow.value = null
        isFlippedFlow.value = false
        sessionCompletedFlow.value = false
        sessionRecapFlow.value = null
        recallStateFlow.value = RecallDraftState(mode = randomRecallMode())
        refreshTick.value = System.currentTimeMillis()
    }

    private fun randomRecallMode(): FlashcardRecallMode {
        return if (kotlin.random.Random.nextBoolean()) {
            FlashcardRecallMode.TYPE_ENGLISH
        } else {
            FlashcardRecallMode.TRANSLATE_VI
        }
    }

    fun onRecallInputChange(text: String) {
        recallStateFlow.update {
            it.copy(input = text)
        }
    }

    fun submitRecallAnswer(): Boolean {
        val current = reviewQueueFlow.value.firstOrNull() ?: return false
        val snapshot = recallStateFlow.value
        if (snapshot.input.trim().isEmpty()) return false
        val evaluation = FlashcardRecallValidator.evaluate(
            mode = snapshot.mode,
            userInput = snapshot.input,
            targetWordEn = current.entry.word,
            targetMeaningVi = current.entry.meaningVi
        )
        recallStateFlow.update {
            it.copy(
                submitted = true,
                wasCorrect = evaluation.isMatch
            )
        }
        if (!evaluation.isMatch) {
            val modeLabel = if (snapshot.mode == FlashcardRecallMode.TYPE_ENGLISH) "Gõ tiếng Anh" else "Dịch tiếng Việt"
            val promptText = if (snapshot.mode == FlashcardRecallMode.TYPE_ENGLISH) {
                current.entry.meaningVi
            } else {
                current.entry.word
            }
            val expected = if (snapshot.mode == FlashcardRecallMode.TYPE_ENGLISH) {
                current.entry.word
            } else {
                current.entry.meaningVi
            }
            viewModelScope.launch {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.FLASHCARD,
                    promptText = "[$modeLabel] $promptText",
                    expectedAnswer = expected,
                    userAnswer = snapshot.input,
                    explanationVi = "${current.entry.word} (${current.entry.ipaUs}): ${current.entry.meaningVi}",
                    customKey = "FLASHCARD:${current.entry.wordNormalized}:${snapshot.mode.name}"
                )
            }
        }
        isFlippedFlow.value = true
        return evaluation.isMatch
    }

    fun toggleFlip() {
        if (!isFlippedFlow.value) {
            val snapshot = recallStateFlow.value
            if (!snapshot.submitted && snapshot.input.trim().isNotEmpty()) {
                submitRecallAnswer()
            } else {
                isFlippedFlow.value = true
            }
            return
        }
        isFlippedFlow.value = false
    }

    fun speakWord(word: String, accent: TtsAccent = TtsAccent.US) {
        ttsManager.speak(word, accent)
    }

    fun gradeCurrentCard(grade: ReviewGrade) {
        val current = reviewQueueFlow.value.firstOrNull() ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val result = Sm2Scheduler.schedule(
                currentEf = current.savedWord.easeFactor,
                currentIntervalDays = current.savedWord.intervalDays,
                currentRepetitions = current.savedWord.repetitions,
                currentLapses = current.savedWord.lapses,
                grade = grade,
                nowMillis = now
            )

            savedWordDao.updateSavedWord(
                current.savedWord.copy(
                    easeFactor = result.easinessFactor,
                    intervalDays = result.intervalDays,
                    repetitions = result.repetitions,
                    lapses = result.lapses,
                    state = result.state.name,
                    nextReviewAt = result.dueAtMillis,
                    lastReviewedAt = now
                )
            )

            val isAccurate = grade != ReviewGrade.AGAIN
            if (!isAccurate) {
                mistakeRepository.recordMistake(
                    sourceSkill = MistakeSourceSkill.FLASHCARD,
                    promptText = "Nghĩa của từ \"${current.entry.word}\" là gì?",
                    expectedAnswer = current.entry.meaningVi,
                    userAnswer = recallStateFlow.value.input,
                    explanationVi = "${current.entry.word} (${current.entry.ipaUs}): ${current.entry.meaningVi}",
                    customKey = "FLASHCARD:${current.entry.wordNormalized}:AGAIN"
                )
            }
            val isFirstTimeLearned = current.savedWord.repetitions == 0 && isAccurate
            val award = progressRepository.recordFlashcardReview(
                isAccurate = isAccurate,
                isFirstTimeLearned = isFirstTimeLearned
            )

            if (isAccurate) sessionAccurateCount += 1
            sessionXpEarned += award.xpAdded
            sessionStreakAfter = award.streakAfter
            if (award.streakIncreased) sessionStreakIncreased = true
            sessionFreezeUsed += award.freezeUsedCount
            if (award.goalJustCompleted) sessionGoalJustCompleted = true

            val remaining = reviewQueueFlow.value.drop(1)
            val newReviewedCount = reviewedCountFlow.value + 1
            reviewedCountFlow.value = newReviewedCount
            reviewQueueFlow.value = remaining
            isFlippedFlow.value = false
            recallStateFlow.value = RecallDraftState(mode = randomRecallMode())
            refreshTick.value = System.currentTimeMillis()

            if (remaining.isEmpty()) {
                val accuracy = if (newReviewedCount > 0) {
                    ((sessionAccurateCount * 100f) / newReviewedCount.toFloat()).roundToInt().coerceIn(0, 100)
                } else {
                    0
                }
                sessionRecapFlow.value = SrsSessionRecapUi(
                    reviewedCount = newReviewedCount,
                    accurateCount = sessionAccurateCount,
                    accuracyPercent = accuracy,
                    xpEarned = sessionXpEarned,
                    streakAfter = sessionStreakAfter,
                    streakIncreased = sessionStreakIncreased,
                    freezeUsedCount = sessionFreezeUsed,
                    goalJustCompleted = sessionGoalJustCompleted,
                    levelCode = activeReviewLevelFlow.value ?: current.entry.cefrLevel
                )
                sessionCompletedFlow.value = true
            } else if (showImagesEnabledSnapshot) {
                ensureImageResolvedForQueue(remaining, activeReviewTopicKeyFlow.value)
            }
        }
    }

    private fun ensureImageResolvedForQueue(cards: List<SavedWordWithEntry>, topicKey: String?) {
        if (cards.isEmpty()) return
        cards.take(2).forEach { target ->
            val entry = target.entry
            val visualMeta = vocabImageCatalog.lookup(entry.word, topicKey)
            val cachedUrl = vocabImageResolver.getCachedUrl(
                word = entry.word,
                imageQuery = visualMeta?.imageQuery,
                explicitImageUrl = visualMeta?.imageUrl
            )
            if (!cachedUrl.isNullOrBlank()) {
                resolvedImageUrlsFlow.update { it + (entry.id to cachedUrl) }
                return@forEach
            }
            if (entry.id in resolvedImageUrlsFlow.value || entry.id in resolvingEntryIdsFlow.value) {
                return@forEach
            }

            resolvingEntryIdsFlow.update { it + entry.id }
            viewModelScope.launch {
                try {
                    val resolved = vocabImageResolver.resolveImageUrl(
                        word = entry.word,
                        partOfSpeech = entry.pos,
                        imageQuery = visualMeta?.imageQuery,
                        explicitImageUrl = visualMeta?.imageUrl
                    )
                    resolvedImageUrlsFlow.update { it + (entry.id to resolved) }
                } finally {
                    resolvingEntryIdsFlow.update { it - entry.id }
                }
            }
        }
    }

    private fun toFlashcardCardUi(
        item: SavedWordWithEntry,
        activeLevel: String?,
        activeTopicKey: String?,
        resolvedImages: Map<Long, String?>,
        resolvingIds: Set<Long>
    ): FlashcardCardUi {
        val previews = Sm2Scheduler.previewAllGrades(
            currentEf = item.savedWord.easeFactor,
            currentIntervalDays = item.savedWord.intervalDays,
            currentRepetitions = item.savedWord.repetitions,
            currentLapses = item.savedWord.lapses
        ).mapValues { (grade, result) -> Sm2Scheduler.formatIntervalLabel(grade, result) }

        val visualMeta = vocabImageCatalog.lookup(item.entry.word, activeTopicKey)
        val cachedOrResolvedUrl = resolvedImages[item.entry.id] ?: vocabImageResolver.getCachedUrl(
            word = item.entry.word,
            imageQuery = visualMeta?.imageQuery,
            explicitImageUrl = visualMeta?.imageUrl
        )

        return FlashcardCardUi(
            item = item,
            examples = decodeOrEmpty(item.entry.examplesJson),
            collocations = decodeOrEmpty(item.entry.collocationsJson),
            synonyms = decodeOrEmpty(item.entry.synonymsJson),
            intervalPreviews = previews,
            visualMeta = visualMeta,
            displayLevel = activeLevel?.takeIf { it.isNotBlank() } ?: item.entry.cefrLevel,
            resolvedImageUrl = cachedOrResolvedUrl,
            isResolvingImage = item.entry.id in resolvingIds
        )
    }

    private inline fun <reified T> decodeOrEmpty(raw: String): List<T> =
        runCatching { json.decodeFromString<List<T>>(raw) }.getOrDefault(emptyList())

    override fun onCleared() {
        ttsManager.stop()
        super.onCleared()
    }
}
