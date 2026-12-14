package com.enziidict.app.feature.listening

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.rememberEnziiSoundEffects
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.SharedWordLookupBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningScreen(
    onBack: () -> Unit,
    viewModel: ListeningViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val sfx = rememberEnziiSoundEffects()
    var showVoicePickerDialog by remember { mutableStateOf(false) }

    val lessonKey = state.activeLesson?.id ?: "none"
    var prevCompSubmitted by remember(lessonKey) { mutableStateOf(state.comprehensionSubmitted) }
    LaunchedEffect(state.comprehensionSubmitted) {
        if (!prevCompSubmitted && state.comprehensionSubmitted) {
            if ((state.comprehensionScorePercent ?: 0) >= 70) {
                sfx.playComplete()
            } else {
                sfx.playWrong()
            }
        }
        prevCompSubmitted = state.comprehensionSubmitted
    }

    var prevDictationMap by remember(lessonKey) { mutableStateOf(state.dictationResults) }
    LaunchedEffect(state.dictationResults) {
        val changedEntry = state.dictationResults.entries.firstOrNull { (lineIdx, result) ->
            prevDictationMap[lineIdx] != result
        }
        if (changedEntry != null) {
            if (changedEntry.value.scorePercent >= 80) {
                sfx.playCorrect()
            } else {
                sfx.playWrong()
            }
        }
        prevDictationMap = state.dictationResults
    }

    BackHandler(enabled = state.activeLesson != null) {
        viewModel.closeLesson()
    }
    BackHandler(enabled = state.activeLesson == null && state.selectedPackLevel != null) {
        viewModel.closeLevel()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.stopAudioOnExit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopAudioOnExit()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val active = state.activeLesson
                    val selectedPack = state.selectedPackLevel
                    when {
                        active != null -> {
                            Column {
                                Text(
                                    text = active.titleVi,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${active.cefrBadge} • ${active.topicVi}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        selectedPack != null -> {
                            Text(selectedPack.groupTitleVi, fontWeight = FontWeight.ExtraBold)
                        }
                        else -> {
                            Text("Luyện nghe", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when {
                                state.activeLesson != null -> viewModel.closeLesson()
                                state.selectedPackLevel != null -> viewModel.closeLevel()
                                else -> {
                                    viewModel.stopAudioOnExit()
                                    onBack()
                                }
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (state.activeLesson == null && state.lessons.isNotEmpty()) {
                        val selectedPack = state.selectedPackLevel
                        val countLabel = if (selectedPack != null) {
                            val list = state.filteredLessons
                            val done = list.count { lesson ->
                                val p = state.progressByLessonId[lesson.id]
                                p?.completedComprehension == true || p?.completedDictation == true
                            }
                            "$done/${list.size} bài"
                        } else {
                            "${state.completedCount}/${state.lessons.size} bài"
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = countLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val activeLesson = state.activeLesson
        if (activeLesson == null) {
            if (state.selectedPackLevel == null) {
                ListeningLevelGridView(
                    state = state,
                    onOpenLevel = viewModel::openLevel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                ListeningCatalogView(
                    lessons = state.filteredLessons,
                    progressByLessonId = state.progressByLessonId,
                    isLoading = state.isLoading,
                    onOpenLesson = viewModel::openLesson,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        } else {
            ListeningLessonWorkspace(
                lesson = activeLesson,
                state = state,
                onTogglePlayPause = viewModel::togglePlayPause,
                onRewind = viewModel::rewindFiveSecondsOrPrevious,
                onReplaySentence = viewModel::replayCurrentSentence,
                onCycleSpeed = {
                    val speeds = listOf(0.75f, 1.0f, 1.25f)
                    val idx = speeds.indexOfFirst { kotlin.math.abs(it - state.speechRate) < 0.05f }
                    val next = speeds[(idx + 1) % speeds.size]
                    viewModel.setSpeechRate(next)
                },
                onOpenVoicePicker = {
                    viewModel.refreshAvailableVoices()
                    showVoicePickerDialog = true
                },
                onSwitchMode = viewModel::switchMode,
                onToggleTranscript = viewModel::toggleTranscript,
                onToggleTranslation = viewModel::toggleVietnameseTranslation,
                onPlayLine = viewModel::playSpecificLine,
                onSelectDictationLine = viewModel::selectDictationLine,
                onSelectComprehensionOption = viewModel::selectComprehensionOption,
                onSubmitComprehension = viewModel::submitComprehension,
                onResetComprehension = viewModel::resetComprehension,
                onUpdateDictationInput = viewModel::updateDictationInput,
                onCheckDictation = viewModel::checkCurrentDictation,
                onToggleRevealDictation = viewModel::toggleRevealDictationLine,
                onWordTap = viewModel::lookupWord,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }

    if (showVoicePickerDialog) {
        TtsVoicePickerDialog(
            availableVoices = state.availableVoices,
            selectedVoiceName = state.selectedVoiceName,
            fallbackAccent = state.fallbackAccent,
            onSelectVoice = { voiceName, accent ->
                viewModel.selectVoice(voiceName, accent)
                showVoicePickerDialog = false
            },
            onDismiss = { showVoicePickerDialog = false }
        )
    }

    state.lookupSheet?.let { lookup ->
        val userFolders = state.folders.filter { !it.folder.isBuiltIn }
            .ifEmpty { state.folders.take(3) }
        val folderNames = userFolders.map { it.folder.name }
            .ifEmpty { listOf(WordFolders.DEFAULT) }
        val targetFolderObj = userFolders.firstOrNull { it.folder.name == lookup.selectedFolderName }
            ?: userFolders.firstOrNull()
        val targetName = targetFolderObj?.folder?.name ?: WordFolders.DEFAULT
        SharedWordLookupBottomSheet(
            queriedWord = lookup.queriedWord,
            isLoading = lookup.isLoading,
            entry = lookup.primaryEntry,
            folderNames = folderNames,
            selectedFolderName = lookup.selectedFolderName,
            statusMessage = lookup.savedMessage,
            onSpeak = viewModel::playLookupWord,
            onSelectFolder = viewModel::selectLookupFolder,
            onSaveEntry = { entry ->
                viewModel.saveLookupWordToFlashcard(entry, targetFolderObj?.folder?.id, targetName)
            },
            onDismiss = viewModel::dismissLookupSheet
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ListeningLessonWorkspace(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onTogglePlayPause: () -> Unit,
    onRewind: () -> Unit,
    onReplaySentence: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenVoicePicker: () -> Unit,
    onSwitchMode: (ListeningMode) -> Unit,
    onToggleTranscript: () -> Unit,
    onToggleTranslation: () -> Unit,
    onPlayLine: (Int) -> Unit,
    onSelectDictationLine: (Int) -> Unit,
    onSelectComprehensionOption: (String, Int) -> Unit,
    onSubmitComprehension: () -> Unit,
    onResetComprehension: () -> Unit,
    onUpdateDictationInput: (Int, String) -> Unit,
    onCheckDictation: () -> Unit,
    onToggleRevealDictation: (Int) -> Unit,
    onWordTap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "audio_player") {
            ListeningAudioPlayerCard(
                lesson = lesson,
                state = state,
                onTogglePlayPause = onTogglePlayPause,
                onRewind = onRewind,
                onReplaySentence = onReplaySentence,
                onCycleSpeed = onCycleSpeed,
                onOpenVoicePicker = onOpenVoicePicker
            )
        }

        state.statusBanner?.let { banner ->
            item(key = "status_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = banner,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        item(key = "mode_switcher") {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ListeningMode.entries.forEachIndexed { idx, mode ->
                    SegmentedButton(
                        selected = state.activeMode == mode,
                        onClick = { onSwitchMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = idx,
                            count = ListeningMode.entries.size
                        )
                    ) {
                        Text(mode.labelVi, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item(key = "practice_panel_${state.activeMode.name}") {
            when (state.activeMode) {
                ListeningMode.COMPREHENSION -> {
                    ComprehensionPanel(
                        lesson = lesson,
                        state = state,
                        onSelectOption = onSelectComprehensionOption,
                        onSubmit = onSubmitComprehension,
                        onReset = onResetComprehension
                    )
                }
                ListeningMode.DICTATION -> {
                    DictationPanel(
                        lesson = lesson,
                        state = state,
                        onSelectLine = onSelectDictationLine,
                        onPlayLine = onPlayLine,
                        onUpdateInput = onUpdateDictationInput,
                        onCheck = onCheckDictation,
                        onToggleReveal = onToggleRevealDictation
                    )
                }
            }
        }

        item(key = "transcript_header") {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Subtitles, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text(
                                    text = "Transcript tương tác",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Chạm từ để tra nghĩa",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = state.showTranscript,
                            onCheckedChange = { onToggleTranscript() }
                        )
                    }
                    if (state.showTranscript) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            FilterChip(
                                selected = state.showVietnameseTranslation,
                                onClick = onToggleTranslation,
                                leadingIcon = {
                                    Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("Dịch tiếng Việt") }
                            )
                        }
                    }
                }
            }
        }

        if (state.showTranscript) {
            itemsIndexed(
                items = lesson.lines,
                key = { idx, _ -> "transcript_line_${lesson.id}_$idx" }
            ) { idx, line ->
                val isCurrent = idx == state.currentLineIndex
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${line.speaker}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            FilledTonalIconButton(
                                onClick = { onPlayLine(idx) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Nghe câu ${idx + 1}",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ListeningTranscriptHelper.splitTokens(line.textEn).forEach { token ->
                                Text(
                                    text = token,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.Underline
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .clickable { onWordTap(token) }
                                        .padding(horizontal = 2.dp, vertical = 1.dp)
                                )
                            }
                        }

                        if (state.showVietnameseTranslation) {
                            Text(
                                text = line.textVi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
