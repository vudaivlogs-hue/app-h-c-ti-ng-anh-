package com.enziidict.app.feature.exam

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.enziidict.app.core.audio.rememberEnziiSoundEffects
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics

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
    val sfx = rememberEnziiSoundEffects()

    var pendingSpeakSectionId by remember { mutableStateOf<String?>(null) }
    var micDeniedMessage by remember { mutableStateOf<String?>(null) }
    var showConfirmExitDialog by remember { mutableStateOf(false) }

    LaunchedEffect(config.examKey) {
        viewModel.initializeExam(config)
    }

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
    var prevSubmission by remember(config.examKey) { mutableStateOf(submission) }
    LaunchedEffect(submission) {
        if (prevSubmission == null && submission != null) {
            sfx.playComplete()
        }
        prevSubmission = submission
    }

    BackHandler(enabled = true) {
        if (submission != null) {
            viewModel.releaseOnExit()
            onExit()
        } else {
            showConfirmExitDialog = true
        }
    }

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
                        DuiMascotView(
                            state = MascotState(
                                mood = if (paper.config.track.isHighLevel) MascotMood.SMART else MascotMood.FOCUSED,
                                motionLevel = MascotMotionLevel.SUBTLE,
                                action = MascotAction.EXAM_CHEER,
                                actionTriggerKey = 1
                            ),
                            size = 38.dp,
                            enableTapReaction = false,
                            modifier = Modifier.padding(end = 6.dp)
                        )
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

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (submission == null && state.isNearTimeLimit) {
                    item(key = "time_warning") {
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
                }

                submission?.let { result ->
                    item(key = "result_summary") {
                        ExamResultSummaryCard(
                            config = paper.config,
                            result = result
                        )
                    }
                }

                val err = micDeniedMessage ?: state.errorMessage
                if (err != null) {
                    item(key = "error_banner") {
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
                }

                val visibleSections = paper.sections.filter { it.skill == state.activeSkill }
                items(
                    items = visibleSections,
                    key = { it.id }
                ) { section ->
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

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}
