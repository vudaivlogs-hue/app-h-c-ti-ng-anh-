package com.enziidict.app.feature.reading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.database.DictionaryRepository
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.model.BilingualParagraph
import com.enziidict.app.core.model.DictionaryEntry
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.OfflineMlKitTranslator
import com.enziidict.app.core.network.SecureApiKeyStore
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.data.local.dao.ReadingDao
import com.enziidict.app.data.local.dao.WordFolderDao
import com.enziidict.app.data.local.entity.BilingualArticle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class BilingualArticleUi(
    val id: Long,
    val titleEn: String,
    val titleVi: String,
    val cefrLevel: String,
    val category: String,
    val paragraphs: List<BilingualParagraph>,
    val readProgress: Float
) {
    val resolvedLevel: VocabPackLevel
        get() = VocabPackLevel.fromCode(cefrLevel) ?: VocabPackLevel.B1

    val isCustom: Boolean
        get() = category.startsWith(ReadingRepository.CUSTOM_CATEGORY_PREFIX)
}

data class WordLookupSheetState(
    val tappedWord: String,
    val isLoading: Boolean = false,
    val matches: List<DictionaryEntry> = emptyList(),
    val selectedFolder: String = WordFolders.DEFAULT,
    val saveStatusMessage: String? = null
)

data class ReadingUiState(
    val selectedPackLevel: VocabPackLevel? = null,
    val showCustomOnly: Boolean = false,
    val allArticles: List<BilingualArticleUi> = emptyList(),
    val articles: List<BilingualArticleUi> = emptyList(),
    val activeArticle: BilingualArticleUi? = null,
    val showVietnameseGlobal: Boolean = true,
    val revealedParagraphIndices: Set<Int> = emptySet(),
    val availableFolders: List<String> = WordFolders.PRESETS,
    val lookupSheet: WordLookupSheetState? = null,
    val isCreatingArticle: Boolean = false,
    val creatorErrorVi: String? = null,
    val hasApiKey: Boolean = false
) {
    val articlesByLevel: Map<VocabPackLevel, List<BilingualArticleUi>>
        get() = VocabPackLevel.entries.associateWith { lvl ->
            allArticles.filter { it.resolvedLevel == lvl }
        }

    val customCount: Int
        get() = allArticles.count { it.isCustom }

    val completedCount: Int
        get() = allArticles.count { it.readProgress >= 1f }
}

private data class ReadingCreatorSnapshot(
    val isCreating: Boolean = false,
    val errorVi: String? = null,
    val hasApiKey: Boolean = false
)

@HiltViewModel
class ReadingViewModel @Inject constructor(
    private val readingDao: ReadingDao,
    private val readingRepository: ReadingRepository,
    private val geminiReadingGeneratorService: GeminiReadingGeneratorService,
    private val offlineMlKitTranslator: OfflineMlKitTranslator,
    private val secureApiKeyStore: SecureApiKeyStore,
    private val settingsDataStore: SettingsDataStore,
    private val dictionaryRepository: DictionaryRepository,
    wordFolderDao: WordFolderDao,
    private val progressRepository: LearningProgressRepository,
    private val json: Json,
    private val ttsManager: TtsManager
) : ViewModel() {

    private val completedArticlesThisSession = mutableSetOf<Long>()

    private val selectedPackLevelFlow = MutableStateFlow<VocabPackLevel?>(null)
    private val showCustomOnlyFlow = MutableStateFlow(false)
    private val activeArticleIdFlow = MutableStateFlow<Long?>(null)
    private val showVietnameseGlobalFlow = MutableStateFlow(true)
    private val revealedParagraphsFlow = MutableStateFlow<Set<Int>>(emptySet())
    private val lookupSheetFlow = MutableStateFlow<WordLookupSheetState?>(null)
    private val creatorFlow = MutableStateFlow(
        ReadingCreatorSnapshot(hasApiKey = secureApiKeyStore.getApiKey().isNotBlank())
    )

    private val articlesFlow = readingDao.observeAllArticles()
    private val foldersFlow = wordFolderDao.observeAllFolders().map { dbFolders ->
        val ordered = LinkedHashSet<String>()
        ordered.addAll(dbFolders.map { it.name })
        if (ordered.isEmpty()) ordered.addAll(WordFolders.PRESETS)
        ordered.toList()
    }

    init {
        viewModelScope.launch {
            readingRepository.ensureSeeded()
        }
    }

    private data class ReadingNavSnapshot(
        val selectedLevel: VocabPackLevel?,
        val showCustomOnly: Boolean,
        val activeArticleId: Long?,
        val showGlobalVi: Boolean,
        val revealed: Set<Int>
    )

    private val navFlow = combine(
        selectedPackLevelFlow,
        showCustomOnlyFlow,
        activeArticleIdFlow,
        showVietnameseGlobalFlow,
        revealedParagraphsFlow
    ) { lvl, customOnly, activeId, showVi, revealed ->
        ReadingNavSnapshot(lvl, customOnly, activeId, showVi, revealed)
    }

    val uiState: StateFlow<ReadingUiState> = combine(
        articlesFlow,
        navFlow,
        foldersFlow,
        lookupSheetFlow,
        creatorFlow
    ) { rawArticles, nav, folders, sheet, creator ->
        val allMapped = rawArticles.map { row ->
            val paragraphs = runCatching {
                json.decodeFromString<List<BilingualParagraph>>(row.paragraphsJson)
            }.getOrDefault(emptyList())
            BilingualArticleUi(
                id = row.id,
                titleEn = row.titleEn,
                titleVi = row.titleVi,
                cefrLevel = row.cefrLevel,
                category = row.category,
                paragraphs = paragraphs,
                readProgress = row.readProgress
            )
        }

        val filtered = when {
            nav.showCustomOnly -> allMapped.filter { it.isCustom }
            nav.selectedLevel != null -> allMapped.filter { it.resolvedLevel == nav.selectedLevel }
            else -> allMapped
        }

        ReadingUiState(
            selectedPackLevel = nav.selectedLevel,
            showCustomOnly = nav.showCustomOnly,
            allArticles = allMapped,
            articles = filtered,
            activeArticle = nav.activeArticleId?.let { id -> allMapped.firstOrNull { it.id == id } },
            showVietnameseGlobal = nav.showGlobalVi,
            revealedParagraphIndices = nav.revealed,
            availableFolders = folders,
            lookupSheet = sheet,
            isCreatingArticle = creator.isCreating,
            creatorErrorVi = creator.errorVi,
            hasApiKey = creator.hasApiKey
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReadingUiState())

    fun refreshApiKeyStatus() {
        creatorFlow.value = creatorFlow.value.copy(hasApiKey = secureApiKeyStore.getApiKey().isNotBlank())
    }

    fun openLevel(level: VocabPackLevel) {
        showCustomOnlyFlow.value = false
        selectedPackLevelFlow.value = level
    }

    fun openCustomArticles() {
        selectedPackLevelFlow.value = null
        showCustomOnlyFlow.value = true
    }

    fun closeLevel() {
        selectedPackLevelFlow.value = null
        showCustomOnlyFlow.value = false
    }

    fun openArticle(articleId: Long) {
        activeArticleIdFlow.value = articleId
        revealedParagraphsFlow.value = emptySet()
    }

    fun closeArticle() {
        activeArticleIdFlow.value = null
        lookupSheetFlow.value = null
    }

    fun clearCreatorError() {
        creatorFlow.value = creatorFlow.value.copy(errorVi = null)
    }

    fun createCustomArticle(
        titleEn: String,
        level: VocabPackLevel,
        rawEnglishText: String,
        onCreated: () -> Unit
    ) {
        val cleanTitle = titleEn.trim().ifEmpty { "Bài đọc tự tạo (${level.code})" }
        val paragraphTexts = rawEnglishText.trim()
            .split(Regex("\\n\\s*\\n|\\r\\n\\s*\\r\\n"))
            .flatMap { block ->
                if (block.length > 420) block.split(Regex("(?<=[.!?])\\s+")).chunked(2).map { it.joinToString(" ") }
                else listOf(block)
            }
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (paragraphTexts.isEmpty()) {
            creatorFlow.value = creatorFlow.value.copy(errorVi = "Hãy dán nội dung tiếng Anh trước khi tạo.")
            return
        }

        creatorFlow.value = creatorFlow.value.copy(isCreating = true, errorVi = null)
        viewModelScope.launch {
            val translatedTitle = offlineMlKitTranslator.translate(cleanTitle, enToVi = true).getOrNull().orEmpty()
            val paragraphs = paragraphTexts.map { en ->
                val vi = offlineMlKitTranslator.translate(en, enToVi = true)
                    .getOrNull()
                    .orEmpty()
                    .ifBlank { "(Tải gói dịch ML Kit trong Cài đặt để tự dịch offline)" }
                BilingualParagraph(en = en, vi = vi)
            }
            val id = readingDao.insertArticle(
                BilingualArticle(
                    titleEn = cleanTitle,
                    titleVi = translatedTitle.ifBlank { cleanTitle },
                    cefrLevel = level.code,
                    category = "${ReadingRepository.CUSTOM_CATEGORY_PREFIX} · Dán",
                    paragraphsJson = json.encodeToString(paragraphs),
                    readProgress = 0f,
                    updatedAt = System.currentTimeMillis()
                )
            )
            creatorFlow.value = creatorFlow.value.copy(isCreating = false, errorVi = null)
            showCustomOnlyFlow.value = true
            selectedPackLevelFlow.value = null
            activeArticleIdFlow.value = id
            onCreated()
        }
    }

    fun generateAiArticle(
        topic: String,
        level: VocabPackLevel,
        onCreated: () -> Unit
    ) {
        val apiKey = secureApiKeyStore.getApiKey()
        creatorFlow.value = creatorFlow.value.copy(
            isCreating = true,
            errorVi = null,
            hasApiKey = apiKey.isNotBlank()
        )
        viewModelScope.launch {
            val model = runCatching {
                settingsDataStore.settingsFlow.first().geminiModel
            }.getOrDefault(GeminiModelPresets.FLASH_25).ifBlank { GeminiModelPresets.FLASH_25 }

            when (val outcome = geminiReadingGeneratorService.generateBilingualArticle(topic, level, apiKey, model)) {
                is GeneratedArticleOutcome.Success -> {
                    val art = outcome.article
                    val id = readingDao.insertArticle(
                        BilingualArticle(
                            titleEn = art.titleEn,
                            titleVi = art.titleVi,
                            cefrLevel = art.cefrLevel,
                            category = art.category,
                            paragraphsJson = json.encodeToString(art.paragraphs),
                            readProgress = 0f,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    creatorFlow.value = creatorFlow.value.copy(isCreating = false, errorVi = null)
                    showCustomOnlyFlow.value = true
                    selectedPackLevelFlow.value = null
                    activeArticleIdFlow.value = id
                    onCreated()
                }
                is GeneratedArticleOutcome.Error -> {
                    creatorFlow.value = creatorFlow.value.copy(isCreating = false, errorVi = outcome.messageVi)
                }
            }
        }
    }

    fun deleteArticle(id: Long) {
        viewModelScope.launch {
            readingDao.deleteArticle(id)
            if (activeArticleIdFlow.value == id) {
                activeArticleIdFlow.value = null
            }
        }
    }

    fun toggleGlobalVietnamese() {
        showVietnameseGlobalFlow.value = !showVietnameseGlobalFlow.value
    }

    fun toggleParagraphVietnamese(index: Int) {
        val current = revealedParagraphsFlow.value
        revealedParagraphsFlow.value = if (index in current) current - index else current + index
    }

    fun markArticleProgress(articleId: Long, progress: Float) {
        viewModelScope.launch {
            readingDao.updateProgress(
                id = articleId,
                progress = progress.coerceIn(0f, 1f),
                updatedAt = System.currentTimeMillis()
            )
            if (progress >= 1f && completedArticlesThisSession.add(articleId)) {
                progressRepository.recordReadingCompleted()
            }
        }
    }

    fun onWordTapped(rawWord: String) {
        val cleaned = rawWord.trim()
        if (cleaned.isEmpty()) return

        val previousFolder = lookupSheetFlow.value?.selectedFolder ?: WordFolders.DEFAULT
        lookupSheetFlow.value = WordLookupSheetState(
            tappedWord = cleaned,
            isLoading = true,
            selectedFolder = previousFolder
        )

        viewModelScope.launch {
            val matches = dictionaryRepository.quickLookup(cleaned)
            lookupSheetFlow.value = WordLookupSheetState(
                tappedWord = cleaned,
                isLoading = false,
                matches = matches,
                selectedFolder = previousFolder
            )
        }
    }

    fun selectSaveFolder(folderName: String) {
        val current = lookupSheetFlow.value ?: return
        lookupSheetFlow.value = current.copy(selectedFolder = folderName, saveStatusMessage = null)
    }

    fun saveEntryToSelectedFolder(entry: DictionaryEntry) {
        val current = lookupSheetFlow.value ?: return
        val folder = current.selectedFolder
        viewModelScope.launch {
            val inserted = dictionaryRepository.saveToFolder(entry.id, folder)
            if (inserted) {
                progressRepository.recordWordSaved()
            }
            lookupSheetFlow.value = current.copy(
                saveStatusMessage = if (inserted) {
                    "Đã lưu \"${entry.word}\" vào thư mục \"$folder\""
                } else {
                    "\"${entry.word}\" đã có sẵn trong thư mục \"$folder\""
                }
            )
        }
    }

    fun dismissLookupSheet() {
        lookupSheetFlow.value = null
    }

    fun speakText(text: String, accent: TtsAccent = TtsAccent.US, rate: Float = 0.95f) {
        ttsManager.speak(text, accent, speechRate = rate)
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    override fun onCleared() {
        ttsManager.stop()
        super.onCleared()
    }
}
