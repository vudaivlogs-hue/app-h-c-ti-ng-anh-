package com.enziidict.app.feature.exam

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamMcqQuestion
import com.enziidict.app.core.model.ExamSection
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.network.ExamAiFeedback
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotLevel
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamRunnerScreen(
    config: ExamLaunchConfig,
    onExit: () -> Unit,
    viewModel: ExamRunnerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isListening by viewModel.isSpeechListening.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = rememberEnziiHaptics()

    var pendingSpeakSectionId by remember { mutableStateOf<String?>(null) }
    var micDeniedMessage by remember { mutableStateOf<String?>(null) }
    var showConfirmExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(config.examKey) {
        viewModel.initializeExam(config)
    }

    // Release TTS & SpeechRecognizer on ON_STOP or dispose
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.releaseOnExit()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.releaseOnExit()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val secId = pendingSpeakSectionId
        pendingSpeakSectionId = null
        if (granted && secId != null) {
            micDeniedMessage = null
            viewModel.toggleSpeakingMic(secId)
        } else if (!granted) {
            micDeniedMessage = "Cần cấp quyền Micro (RECORD_AUDIO) để thu âm Speaking, hoặc bạn có thể nhập trực tiếp câu trả lời."
        }
    }

    if (showConfirmExitDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmExitDialog = false },
            title = { Text("Thoát khỏi phòng thi?", fontWeight = FontWeight.Bold) },
            text = { Text("Bài thi hiện tại chưa được nộp. Bạn có chắc muốn thoát không?") },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmExitDialog = false
                        viewModel.releaseOnExit()
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Thoát")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmExitDialog = false }) {
                    Text("Làm tiếp")
                }
            }
        )
    }

    val paper = state.paper
    if (paper == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }
        return
    }

    val submission = state.submissionResult

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = paper.config.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (submission != null) {
                                viewModel.releaseOnExit()
                                onExit()
                            } else {
                                showConfirmExitDialog = true
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Thoát")
                    }
                },
                actions = {
                    if (submission == null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (state.isNearTimeLimit) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccessTime,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (state.isNearTimeLimit) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                                Text(
                                    text = formatCountdownSeconds(state.remainingSeconds),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (state.isNearTimeLimit) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (submission == null) {
                        val allMcqs = paper.sections.sumOf { it.questions.size }
                        val answeredMcqs = state.mcqAnswers.size
                        Text(
                            text = if (allMcqs > 0) "Đã chọn $answeredMcqs/$allMcqs câu" else "Bài tự luận / nói",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                haptics.confirm()
                                viewModel.submitExam(timedOut = false)
                            },
                            enabled = !state.isSubmitting,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (state.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Đang chấm...")
                            } else {
                                Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nộp bài", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.releaseOnExit()
                                onExit()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Quay lại Trung tâm Luyện thi", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (paper.config.skills.size > 1) {
                val tabIdx = paper.config.skills.indexOf(state.activeSkill).coerceAtLeast(0)
                TabRow(selectedTabIndex = tabIdx) {
                    paper.config.skills.forEachIndexed { idx, skill ->
                        Tab(
                            selected = idx == tabIdx,
                            onClick = {
                                haptics.lightTap()
                                viewModel.selectSkillTab(skill)
                            },
                            text = {
                                Text(
                                    text = skill.labelVi,
                                    fontWeight = if (idx == tabIdx) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (submission == null && state.isNearTimeLimit) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = "Sắp hết giờ (${formatCountdownSeconds(state.remainingSeconds)}) — hãy rà soát đáp án trước khi đồng hồ tự động nộp bài!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                submission?.let { result ->
                    ExamResultSummaryCard(
                        config = paper.config,
                        result = result
                    )
                }

                val err = micDeniedMessage ?: state.errorMessage
                if (err != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Text(
                            text = err,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                val visibleSections = paper.sections.filter { it.skill == state.activeSkill }
                visibleSections.forEach { section ->
                    ExamSectionCard(
                        section = section,
                        state = state,
                        isListeningMic = isListening && state.activeSpeakingSectionId == section.id,
                        showReviewMode = submission != null,
                        feedback = submission?.sectionFeedbacks?.get(section.id),
                        onSelectMcq = { qId, idx ->
                            haptics.lightTap()
                            viewModel.selectMcqAnswer(qId, idx)
                        },
                        onUpdateText = { text -> viewModel.updateProductiveText(section.id, text) },
                        onToggleAudio = {
                            haptics.lightTap()
                            viewModel.toggleSectionAudio(section)
                        },
                        onSelectAccent = viewModel::setTtsAccent,
                        onSelectRate = viewModel::setAudioRate,
                        onToggleMic = {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) {
                                micDeniedMessage = null
                                viewModel.toggleSpeakingMic(section.id)
                            } else {
                                pendingSpeakSectionId = section.id
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun ExamResultSummaryCard(
    config: ExamLaunchConfig,
    result: ExamSubmissionResultUi
) {
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DuiMascotView(
                    state = MascotState(
                        mood = if (config.track.isHighLevel && result.overallScorePercent >= 70) {
                            MascotMood.SMART
                        } else {
                            MascotMood.HAPPY
                        },
                        level = if (config.track.isHighLevel) MascotLevel.ADVANCED else MascotLevel.INTERMEDIATE,
                        badgeOverride = config.track.shortLabel,
                        motionLevel = MascotMotionLevel.SUBTLE
                    ),
                    size = 64.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (result.timedOutAutoSubmit) "Hết giờ — Đã tự động nộp bài!" else "Hoàn thành bài thi!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Kết quả: ${result.bandOrScoreLabel} (${result.overallScorePercent}%) • +${result.xpEarned} XP",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (result.totalMcqCount > 0) {
                        Text(
                            text = "Trắc nghiệm: ${result.correctMcqCount}/${result.totalMcqCount} câu đúng • Thời gian: ${formatCountdownSeconds(result.timeSpentSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            result.gradingNoteVi?.let { note ->
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExamSectionCard(
    section: ExamSection,
    state: ExamRunnerUiState,
    isListeningMic: Boolean,
    showReviewMode: Boolean,
    feedback: ExamAiFeedback?,
    onSelectMcq: (String, Int) -> Unit,
    onUpdateText: (String) -> Unit,
    onToggleAudio: () -> Unit,
    onSelectAccent: (TtsAccent) -> Unit,
    onSelectRate: (Float) -> Unit,
    onToggleMic: () -> Unit
) {
    var showWritingTips by remember { mutableStateOf(false) }

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = section.titleVi,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            when (section.skill) {
                ExamSkill.READING -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = section.passageOrScriptEn,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    section.questions.forEach { q ->
                        McqQuestionBlock(
                            question = q,
                            selectedIndex = state.mcqAnswers[q.id],
                            showReviewMode = showReviewMode,
                            onSelect = { idx -> onSelectMcq(q.id, idx) }
                        )
                    }
                }

                ExamSkill.LISTENING -> {
                    val isPlaying = state.playingAudioSectionId == section.id
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TtsAccent.entries.forEach { acc ->
                            FilterChip(
                                selected = state.ttsAccent == acc,
                                onClick = { onSelectAccent(acc) },
                                label = { Text("Giọng ${acc.label}") }
                            )
                        }
                        listOf(0.85f to "0.85x", 1.0f to "1.0x", 1.15f to "1.15x").forEach { (r, lbl) ->
                            FilterChip(
                                selected = state.audioRate == r,
                                onClick = { onSelectRate(r) },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Button(
                        onClick = onToggleAudio,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isPlaying) "Dừng phát audio" else "Nghe đoạn hội thoại / bài nói")
                    }

                    if (showReviewMode) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Transcript đối chiếu",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = section.passageOrScriptEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    section.questions.forEach { q ->
                        McqQuestionBlock(
                            question = q,
                            selectedIndex = state.mcqAnswers[q.id],
                            showReviewMode = showReviewMode,
                            onSelect = { idx -> onSelectMcq(q.id, idx) }
                        )
                    }
                }

                ExamSkill.WRITING -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = section.passageOrScriptEn,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    val textVal = state.productiveTexts[section.id].orEmpty()
                    val wordCount = countWords(textVal)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Số từ: $wordCount / ${section.writingMinWords} từ",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (wordCount >= section.writingMinWords) {
                                Color(0xFF15803D)
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                        if (section.writingHintVi.isNotBlank()) {
                            TextButton(onClick = { showWritingTips = !showWritingTips }) {
                                Text(if (showWritingTips) "Ẩn gợi ý" else "Gợi ý dàn ý")
                            }
                        }
                    }

                    if (showWritingTips) {
                        Text(
                            text = section.writingHintVi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = textVal,
                        onValueChange = onUpdateText,
                        enabled = !showReviewMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp),
                        label = { Text("Bài làm tiếng Anh của bạn") },
                        placeholder = { Text("Viết câu trả lời rõ cấu trúc mở – thân – kết...") }
                    )

                    feedback?.let { fb ->
                        ProductiveAiFeedbackBox(feedback = fb)
                    }
                }

                ExamSkill.SPEAKING -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = section.passageOrScriptEn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            section.speakingCuePoints.forEach { cue ->
                                Text(
                                    text = "• $cue",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val isPlayingPrompt = state.playingAudioSectionId == section.id
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleAudio,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (isPlayingPrompt) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isPlayingPrompt) "Dừng" else "Nghe đề", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onToggleMic,
                            enabled = !showReviewMode,
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Icon(
                                if (isListeningMic) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isListeningMic) "Dừng thu" else "Nói trả lời", maxLines = 1)
                        }
                    }

                    if (isListeningMic && state.partialSpeechText.isNotBlank()) {
                        Text(
                            text = "Đang nhận diện: \"${state.partialSpeechText}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    val spokenVal = state.productiveTexts[section.id].orEmpty()
                    OutlinedTextField(
                        value = spokenVal,
                        onValueChange = onUpdateText,
                        enabled = !showReviewMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        label = { Text("Câu trả lời đã nhận diện / tự nhập") },
                        placeholder = { Text("Bấm \"Nói trả lời\" để thu âm hoặc gõ câu trả lời tiếng Anh...") }
                    )

                    feedback?.let { fb ->
                        ProductiveAiFeedbackBox(feedback = fb)
                    }
                }
            }
        }
    }
}

@Composable
private fun McqQuestionBlock(
    question: ExamMcqQuestion,
    selectedIndex: Int?,
    showReviewMode: Boolean,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        Text(
            text = question.promptEn,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
        question.options.forEachIndexed { idx, opt ->
            val isSelected = selectedIndex == idx
            val isCorrect = idx == question.correctIndex
            val rowBg = when {
                showReviewMode && isCorrect -> Color(0xFFD8F5E3)
                showReviewMode && isSelected && !isCorrect -> Color(0xFFFEE2E2)
                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else -> MaterialTheme.colorScheme.surface
            }
            Surface(
                onClick = { if (!showReviewMode) onSelect(idx) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = rowBg,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { if (!showReviewMode) onSelect(idx) }
                    )
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (showReviewMode) {
            Text(
                text = "Giải thích: ${question.explanationVi}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF0D6832),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProductiveAiFeedbackBox(feedback: ExamAiFeedback) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Nhận xét chấm bài",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${feedback.bandLabel} (${feedback.scorePercent}%)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (feedback.strengthsVi.isNotEmpty()) {
                Text(
                    text = "Điểm tốt:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF15803D)
                )
                feedback.strengthsVi.forEach { s ->
                    Text("• $s", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (feedback.improvementsVi.isNotEmpty()) {
                Text(
                    text = "Cần cải thiện:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB45309)
                )
                feedback.improvementsVi.forEach { imp ->
                    Text("• $imp", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (feedback.sampleAnswerEn.isNotBlank()) {
                Text(
                    text = "Gợi ý diễn đạt nâng cao: \"${feedback.sampleAnswerEn}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun countWords(text: String): Int {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    return trimmed.split(Regex("\\s+")).size
}

private fun formatCountdownSeconds(totalSeconds: Int): String {
    val s = totalSeconds.coerceAtLeast(0)
    val hrs = s / 3600
    val mins = (s % 3600) / 60
    val secs = s % 60
    return if (hrs > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
