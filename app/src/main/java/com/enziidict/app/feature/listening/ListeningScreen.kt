package com.enziidict.app.feature.listening

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.DetailedPronunciationResult
import com.enziidict.app.core.audio.DeviceTtsVoice
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.WordMatchStatus
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.data.local.dao.WordFolderWithCount
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeningScreen(
    onBack: () -> Unit,
    viewModel: ListeningViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showVoicePickerDialog by remember { mutableStateOf(false) }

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
                    if (active == null) {
                        Text("Luyện nghe", fontWeight = FontWeight.ExtraBold)
                    } else {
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
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (state.activeLesson != null) {
                                viewModel.closeLesson()
                            } else {
                                viewModel.stopAudioOnExit()
                                onBack()
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (state.activeLesson == null && state.lessons.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "${state.completedCount}/${state.lessons.size} bài",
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
            ListeningCatalogView(
                state = state,
                onSelectLevel = viewModel::selectLevelFilter,
                onOpenLesson = viewModel::openLesson,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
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
        WordLookupBottomSheet(
            sheet = lookup,
            folders = state.folders,
            onPlayWord = viewModel::playLookupWord,
            onSelectFolder = viewModel::selectLookupFolder,
            onSaveWord = { entry, folderId, folderName ->
                viewModel.saveLookupWordToFlashcard(entry, folderId, folderName)
            },
            onDismiss = viewModel::dismissLookupSheet
        )
    }
}

@Composable
private fun ListeningCatalogView(
    state: ListeningUiState,
    onSelectLevel: (ListeningLevelGroup) -> Unit,
    onOpenLesson: (ListeningLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ListeningLevelGroup.entries) { group ->
                FilterChip(
                    selected = state.selectedLevel == group,
                    onClick = { onSelectLevel(group) },
                    label = { Text(group.labelVi, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.filteredLessons, key = { it.id }) { lesson ->
                val progress = state.progressByLessonId[lesson.id]
                ListeningLessonCard(
                    lesson = lesson,
                    progress = progress,
                    onClick = { onOpenLesson(lesson) }
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ListeningLessonCard(
    lesson: ListeningLesson,
    progress: ListeningProgressEntity?,
    onClick: () -> Unit
) {
    val isDone = progress?.completedComprehension == true || progress?.completedDictation == true
    BentoCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = lesson.cefrBadge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = lesson.topicVi,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isDone) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Đã hoàn thành",
                        tint = Color(0xFF15803D),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = lesson.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = lesson.titleVi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (lesson.durationLabel.isNotBlank()) {
                    Text(
                        text = "${lesson.lines.size} câu • ${lesson.durationLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (progress?.completedComprehension == true) {
                    ProgressScorePill(label = "Nghe hiểu ${progress.comprehensionBestScore}%")
                }
                if (progress?.completedDictation == true) {
                    ProgressScorePill(label = "Chính tả ${progress.dictationBestScore}%")
                }
            }
        }
    }
}

@Composable
private fun ProgressScorePill(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFD8F5E3)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0D6832)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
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
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Audio Player Control Card
        ListeningAudioPlayerCard(
            lesson = lesson,
            state = state,
            onTogglePlayPause = onTogglePlayPause,
            onRewind = onRewind,
            onReplaySentence = onReplaySentence,
            onCycleSpeed = onCycleSpeed,
            onOpenVoicePicker = onOpenVoicePicker
        )

        state.statusBanner?.let { banner ->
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

        // Mode Switcher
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

        // Active Practice Panel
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

        // Toggleable Interactive Bilingual Transcript
        InteractiveTranscriptCard(
            lesson = lesson,
            state = state,
            onToggleTranscript = onToggleTranscript,
            onToggleTranslation = onToggleTranslation,
            onPlayLine = onPlayLine,
            onWordTap = onWordTap
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ListeningAudioPlayerCard(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onTogglePlayPause: () -> Unit,
    onRewind: () -> Unit,
    onReplaySentence: () -> Unit,
    onCycleSpeed: () -> Unit,
    onOpenVoicePicker: () -> Unit
) {
    val totalLines = lesson.lines.size.coerceAtLeast(1)
    val currentDisplay = (state.currentLineIndex + 1).coerceIn(1, totalLines)
    val activeVoiceLabel = state.availableVoices
        .firstOrNull { it.name == state.selectedVoiceName }
        ?.labelVi
        ?: "Giọng ${state.fallbackAccent.label}"
    val speedLabel = when {
        state.speechRate < 0.85f -> "0.75x"
        state.speechRate > 1.15f -> "1.25x"
        else -> "1.0x"
    }

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Icon(
                        imageVector = Icons.Default.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Câu $currentDisplay/$totalLines",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onCycleSpeed,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(speedLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(
                        onClick = onOpenVoicePicker,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text(
                                text = activeVoiceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onRewind) {
                    Icon(Icons.Default.Replay5, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Lùi 5s")
                }

                Surface(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (state.isPlaying) "Tạm dừng" else "Phát",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                OutlinedButton(onClick = onReplaySentence) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nghe lại câu")
                }
            }
        }
    }
}

@Composable
private fun ComprehensionPanel(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onSelectOption: (String, Int) -> Unit,
    onSubmit: () -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.comprehensionScorePercent?.let { score ->
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                containerColor = if (score >= 70) Color(0xFFD8F5E3) else MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DuiMascotView(
                        state = MascotState(
                            mood = if (score >= 70) MascotMood.HAPPY else MascotMood.FOCUSED,
                            motionLevel = MascotMotionLevel.SUBTLE
                        ),
                        size = 48.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kết quả Nghe hiểu: $score%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (score >= 70) {
                                "Tuyệt vời! Bạn nắm ý chính rất chắc."
                            } else {
                                "Thử bật Transcript ở dưới để kiểm tra từ khóa bạn vừa bỏ lỡ nhé!"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    TextButton(onClick = onReset) {
                        Text("Làm lại")
                    }
                }
            }
        }

        lesson.questions.forEachIndexed { qIdx, question ->
            val selectedOpt = state.selectedAnswers[question.id]
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Câu ${qIdx + 1}: ${question.promptEn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    question.options.forEachIndexed { optIdx, optionText ->
                        val isSelected = selectedOpt == optIdx
                        val isCorrectOpt = optIdx == question.correctIndex
                        val bg = when {
                            !state.comprehensionSubmitted && isSelected -> MaterialTheme.colorScheme.primaryContainer
                            state.comprehensionSubmitted && isCorrectOpt -> Color(0xFFD8F5E3)
                            state.comprehensionSubmitted && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        Surface(
                            onClick = { onSelectOption(question.id, optIdx) },
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = if (isSelected && !state.comprehensionSubmitted) {
                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${('A' + optIdx)}. $optionText",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected || (state.comprehensionSubmitted && isCorrectOpt)) {
                                    FontWeight.SemiBold
                                } else FontWeight.Normal
                            )
                        }
                    }

                    if (state.comprehensionSubmitted && question.explanationVi.isNotBlank()) {
                        Text(
                            text = "Giải thích: ${question.explanationVi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (!state.comprehensionSubmitted && lesson.questions.isNotEmpty()) {
            Button(
                onClick = onSubmit,
                enabled = state.selectedAnswers.size == lesson.questions.size,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Chấm điểm Nghe hiểu (${state.selectedAnswers.size}/${lesson.questions.size})")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictationPanel(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onSelectLine: (Int) -> Unit,
    onPlayLine: (Int) -> Unit,
    onUpdateInput: (Int, String) -> Unit,
    onCheck: () -> Unit,
    onToggleReveal: (Int) -> Unit
) {
    val lines = lesson.lines
    if (lines.isEmpty()) return
    val idx = state.currentLineIndex.coerceIn(0, lines.lastIndex)
    val line = lines[idx]
    val input = state.dictationInputs[idx].orEmpty()
    val result: DetailedPronunciationResult? = state.dictationResults[idx]
    val revealed = idx in state.showDictationAnswerForLine

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chép chính tả câu ${idx + 1}/${lines.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = line.speaker,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSelectLine((idx - 1).coerceAtLeast(0)) },
                    enabled = idx > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Câu trước")
                }
                FilledTonalButton(
                    onClick = { onPlayLine(idx) },
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nghe câu ${idx + 1}")
                }
                OutlinedButton(
                    onClick = { onSelectLine((idx + 1).coerceAtMost(lines.lastIndex)) },
                    enabled = idx < lines.lastIndex,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Câu tiếp")
                }
            }

            OutlinedTextField(
                value = input,
                onValueChange = { onUpdateInput(idx, it) },
                label = { Text("Gõ lại chính xác câu tiếng Anh bạn nghe được") },
                placeholder = { Text("Ví dụ: Good morning...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCheck,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Kiểm tra chính tả")
                }
                TextButton(onClick = { onToggleReveal(idx) }) {
                    Icon(
                        imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (revealed) "Ẩn đáp án" else "Hiện đáp án")
                }
            }

            if (result != null) {
                HorizontalDivider()
                Text(
                    text = "Đối chiếu từng từ (${result.scorePercent}%):",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.wordMatches.forEach { item ->
                        val (chipBg, chipFg) = when (item.status) {
                            WordMatchStatus.CORRECT -> Color(0xFFD8F5E3) to Color(0xFF0D6832)
                            WordMatchStatus.MISPRONOUNCED -> Color(0xFFFEF3C7) to Color(0xFF92400E)
                            WordMatchStatus.MISSED -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
                        }
                        val label = when {
                            item.status == WordMatchStatus.MISPRONOUNCED && !item.heardWord.isNullOrBlank() ->
                                "${item.displayWord} (bạn gõ: ${item.heardWord})"
                            item.status == WordMatchStatus.MISSED -> "${item.displayWord} (thiếu)"
                            else -> item.displayWord
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = chipBg
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = chipFg
                            )
                        }
                    }
                }
                Text(
                    text = "Chú thích: Xanh = đúng • Vàng = gõ sai/lệch • Đỏ = bị thiếu",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (revealed) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = line.textEn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveTranscriptCard(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onToggleTranscript: () -> Unit,
    onToggleTranslation: () -> Unit,
    onPlayLine: (Int) -> Unit,
    onWordTap: (String) -> Unit
) {
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            text = "Chạm vào bất kỳ từ nào để tra nghĩa & lưu Flashcard",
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

                lesson.lines.forEachIndexed { idx, line ->
                    val isCurrent = idx == state.currentLineIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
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
        }
    }
}

@Composable
private fun TtsVoicePickerDialog(
    availableVoices: List<DeviceTtsVoice>,
    selectedVoiceName: String?,
    fallbackAccent: TtsAccent,
    onSelectVoice: (String?, TtsAccent) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn giọng đọc tiếng Anh", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectVoice(null, TtsAccent.US) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedVoiceName == null && fallbackAccent == TtsAccent.US,
                        onClick = { onSelectVoice(null, TtsAccent.US) }
                    )
                    Text("Mặc định Anh - Mỹ (US)")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectVoice(null, TtsAccent.UK) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedVoiceName == null && fallbackAccent == TtsAccent.UK,
                        onClick = { onSelectVoice(null, TtsAccent.UK) }
                    )
                    Text("Mặc định Anh - Anh (UK)")
                }

                if (availableVoices.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "Giọng khả dụng trên thiết bị:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    availableVoices.forEach { voice ->
                        val accentGuess = if (voice.localeTag.contains("GB", ignoreCase = true)) {
                            TtsAccent.UK
                        } else {
                            TtsAccent.US
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVoice(voice.name, accentGuess) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedVoiceName == voice.name,
                                onClick = { onSelectVoice(voice.name, accentGuess) }
                            )
                            Column {
                                Text(voice.labelVi, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = voice.localeTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WordLookupBottomSheet(
    sheet: WordLookupSheetState,
    folders: List<WordFolderWithCount>,
    onPlayWord: (String, TtsAccent) -> Unit,
    onSelectFolder: (String) -> Unit,
    onSaveWord: (com.enziidict.app.core.model.DictionaryEntry, Long?, String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sheet.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                    Text("Đang tra từ \"${sheet.queriedWord}\"...")
                }
            } else {
                val entry = sheet.primaryEntry
                if (entry == null) {
                    Text(
                        text = sheet.queriedWord,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Không tìm thấy mục từ khớp trực tiếp trong từ điển offline (có thể là dạng chia động từ/số nhiều).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(onClick = { onPlayWord(sheet.queriedWord, TtsAccent.US) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nghe phát âm \"${sheet.queriedWord}\"")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.word,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold
                            )
                            val ipaText = entry.ipaUs.ifBlank { entry.ipaUk }
                            Text(
                                text = listOf(entry.pos, ipaText).filter { it.isNotBlank() }.joinToString(" • "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalButton(onClick = { onPlayWord(entry.word, TtsAccent.US) }) {
                                Text("US")
                            }
                            FilledTonalButton(onClick = { onPlayWord(entry.word, TtsAccent.UK) }) {
                                Text("UK")
                            }
                        }
                    }

                    Text(
                        text = entry.meaningVi,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    val userFolders = folders.filter { !it.folder.isBuiltIn }
                        .ifEmpty { folders.take(3) }
                    val targetFolderObj = userFolders.firstOrNull { it.folder.name == sheet.selectedFolderName }
                    val targetName = targetFolderObj?.folder?.name
                        ?: userFolders.firstOrNull()?.folder?.name
                        ?: WordFolders.DEFAULT

                    Text(
                        text = "Lưu vào thư mục Flashcard:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (userFolders.isEmpty()) {
                            FilterChip(
                                selected = true,
                                onClick = { onSelectFolder(WordFolders.DEFAULT) },
                                label = { Text(WordFolders.DEFAULT) }
                            )
                        } else {
                            userFolders.forEach { fw ->
                                FilterChip(
                                    selected = fw.folder.name == targetName,
                                    onClick = { onSelectFolder(fw.folder.name) },
                                    label = { Text(fw.folder.name) }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveWord(entry, targetFolderObj?.folder?.id, targetName)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lưu Flashcard vào \"$targetName\"")
                    }

                    sheet.savedMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0D6832),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
