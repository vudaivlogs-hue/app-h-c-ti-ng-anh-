package com.enziidict.app.feature.audio

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.core.database.VocabPackSeeder
import com.enziidict.app.core.model.ExampleItem
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.data.local.dao.SavedWordWithEntry
import com.enziidict.app.feature.listening.ListeningRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import javax.inject.Inject

data class HandsFreeUiState(
    val selectedSource: HandsFreeSource = HandsFreeSource.SRS_DUE,
    val selectedLevel: VocabPackLevel = VocabPackLevel.A1,
    val isLoadingQueue: Boolean = false,
    val playback: HandsFreePlaybackState = HandsFreePlaybackState()
)

@HiltViewModel
class HandsFreeViewModel @Inject constructor(
    private val controller: HandsFreePlaybackController,
    private val savedWordDao: SavedWordDao,
    private val vocabPackSeeder: VocabPackSeeder,
    private val listeningRepository: ListeningRepository,
    private val json: Json
) : ViewModel() {

    private val _uiState = MutableStateFlow(HandsFreeUiState())
    val uiState: StateFlow<HandsFreeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            controller.state.collect { playback ->
                _uiState.update { it.copy(playback = playback) }
            }
        }
        if (controller.state.value.queue.isEmpty()) {
            loadSource(HandsFreeSource.SRS_DUE)
        }
    }

    fun selectSource(source: HandsFreeSource) {
        _uiState.update { it.copy(selectedSource = source) }
        loadSource(source)
    }

    fun selectVocabLevel(level: VocabPackLevel) {
        _uiState.update { it.copy(selectedLevel = level, selectedSource = HandsFreeSource.VOCAB_LEVEL) }
        loadSource(HandsFreeSource.VOCAB_LEVEL, level)
    }

    private fun loadSource(source: HandsFreeSource, level: VocabPackLevel = _uiState.value.selectedLevel) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingQueue = true) }
            val items = when (source) {
                HandsFreeSource.SRS_DUE -> {
                    val now = System.currentTimeMillis()
                    val allSaved = savedWordDao.observeAllSavedWords().first()
                    val due = allSaved.filter {
                        it.savedWord.nextReviewAt in 1..now
                    }
                    (if (due.isNotEmpty()) due else allSaved.take(20)).map { toQueueItem(it, "Sổ tay") }
                }
                HandsFreeSource.ALL_SAVED -> {
                    savedWordDao.observeAllSavedWords().first()
                        .take(50)
                        .map { toQueueItem(it, it.savedWord.folderName) }
                }
                HandsFreeSource.VOCAB_LEVEL -> {
                    vocabPackSeeder.seedForLevelIfNeeded(level.code)
                    val allSaved = savedWordDao.observeAllSavedWords().first()
                    val matched = allSaved.filter {
                        it.entry.cefrLevel.equals(level.code, ignoreCase = true) ||
                            it.savedWord.folderName.contains(level.code, ignoreCase = true)
                    }.take(40)
                    matched.map { toQueueItem(it, level.code) }
                }
                HandsFreeSource.LISTENING -> {
                    listeningRepository.getLessons().flatMap { lesson ->
                        lesson.lines.mapIndexed { idx, line ->
                            HandsFreeQueueItem(
                                id = "${lesson.id}_$idx",
                                titleEn = line.textEn,
                                meaningVi = line.textVi,
                                sourceLabel = "${lesson.cefrBadge} • ${lesson.titleVi}"
                            )
                        }
                    }.take(40)
                }
            }
            controller.setQueue(items, resetIndex = true)
            _uiState.update { it.copy(isLoadingQueue = false) }
        }
    }

    private fun toQueueItem(row: SavedWordWithEntry, sourceLabel: String): HandsFreeQueueItem {
        val exampleEn = runCatching {
            json.decodeFromString<List<ExampleItem>>(row.entry.examplesJson).firstOrNull()?.en.orEmpty()
        }.getOrDefault("")
        val shortMeaning = row.entry.meaningVi.lineSequence().firstOrNull()?.trim().orEmpty()
        return HandsFreeQueueItem(
            id = "word_${row.savedWord.id}",
            titleEn = row.entry.word,
            subtitleIpa = row.entry.ipaUs.ifBlank { row.entry.ipaUk },
            meaningVi = shortMeaning,
            exampleEn = exampleEn,
            sourceLabel = sourceLabel
        )
    }

    fun updateSpeechRate(rate: Float) = controller.updateConfig { it.copy(speechRate = rate) }
    fun updatePauseSeconds(seconds: Float) = controller.updateConfig { it.copy(pauseSeconds = seconds) }
    fun toggleSpeakVietnamese() = controller.updateConfig { it.copy(speakVietnamese = !it.speakVietnamese) }
    fun toggleSpeakExample() = controller.updateConfig { it.copy(speakExample = !it.speakExample) }
    fun toggleLoop() = controller.updateConfig { it.copy(loopPlaylist = !it.loopPlaylist) }
    fun updateSleepTimer(minutes: Int) = controller.updateConfig { it.copy(sleepTimerMinutes = minutes) }

    fun togglePlayPause(context: Context) = controller.togglePlayPause(context)
    fun skipNext(context: Context) = controller.skipNext(context)
    fun skipPrevious(context: Context) = controller.skipPrevious(context)
    fun stop(context: Context) = controller.stop(context)
    fun jumpToIndex(context: Context, index: Int) = controller.startPlayback(context, startIndex = index)
}
