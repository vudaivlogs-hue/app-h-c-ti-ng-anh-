package com.enziidict.app.feature.exam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.model.ExamCatalogItem
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamStandards
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotLevel
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics
import com.enziidict.app.ui.theme.EnziiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamHubScreen(
    initialTrack: ExamTrack? = null,
    initialSkill: ExamSkill? = null,
    onInitialTrackConsumed: () -> Unit = {},
    onStartExam: (ExamLaunchConfig) -> Unit,
    onBack: () -> Unit,
    viewModel: ExamHubViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    var pendingInfoConfig by remember { mutableStateOf<ExamLaunchConfig?>(null) }
    var showFullTestDialog by remember { mutableStateOf(false) }

    LaunchedEffect(initialTrack, initialSkill) {
        if (initialTrack != null || initialSkill != null) {
            viewModel.applyInitialSelection(initialTrack, initialSkill)
            onInitialTrackConsumed()
        }
    }

    pendingInfoConfig?.let { launchCfg ->
        ExamInfoBottomSheet(
            config = launchCfg,
            latestAttempt = state.latestAttemptByKey[launchCfg.examKey],
            onDismiss = { pendingInfoConfig = null },
            onConfirmStart = {
                pendingInfoConfig = null
                onStartExam(launchCfg)
            }
        )
    }

    if (showFullTestDialog) {
        FullTestConfigDialog(
            track = state.selectedTrack,
            onDismiss = { showFullTestDialog = false },
            onStartFullTest = { skills, testNum ->
                showFullTestDialog = false
                val cfg = viewModel.buildFullTestLaunchConfig(skills, testNum)
                pendingInfoConfig = cfg
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Trung tâm Luyện thi", fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "${state.selectedTrack.labelVi} • ${state.completedCountInSkill}/${ExamBankGenerator.TESTS_PER_SKILL} đề ${state.selectedSkill.labelVi}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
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
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val selectedItem = state.selectedCatalogItem
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${selectedItem.track.labelVi} ${selectedItem.skill.labelVi} • ${selectedItem.title}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedItem.spec.structureSummaryVi,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = {
                            haptics.confirm()
                            pendingInfoConfig = viewModel.buildSingleLaunchConfig(selectedItem)
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bắt đầu", fontWeight = FontWeight.Bold)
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
            // Track switcher (A1–B1, B2–C2, IELTS, TOEIC)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExamTrack.entries.forEach { track ->
                    FilterChip(
                        selected = state.selectedTrack == track,
                        onClick = {
                            haptics.lightTap()
                            viewModel.selectTrack(track)
                        },
                        label = {
                            Text(
                                text = track.labelVi,
                                fontWeight = if (state.selectedTrack == track) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            // 4 Skill Tabs: Reading, Listening, Writing, Speaking
            val selectedTabIndex = ExamSkill.entries.indexOf(state.selectedSkill).coerceAtLeast(0)
            TabRow(selectedTabIndex = selectedTabIndex) {
                ExamSkill.entries.forEachIndexed { idx, skill ->
                    Tab(
                        selected = selectedTabIndex == idx,
                        onClick = {
                            haptics.lightTap()
                            viewModel.selectSkill(skill)
                        },
                        text = {
                            Text(
                                text = skill.labelVi,
                                fontWeight = if (selectedTabIndex == idx) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mini Test + Full Test (4 skills) Action Cards
                item(key = "quick_modes") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoCard(
                            onClick = {
                                haptics.lightTap()
                                pendingInfoConfig = viewModel.buildMiniTestLaunchConfig()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            cornerRadius = 18.dp,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Shuffle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Mini Test",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Đề ngẫu nhiên • 6–12 phút luyện nhanh ${state.selectedSkill.labelVi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        BentoCard(
                            onClick = {
                                haptics.lightTap()
                                showFullTestDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            cornerRadius = 18.dp,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.82f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Assignment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Full Test",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "4 kỹ năng chuẩn quốc tế hoặc tự chọn kỹ năng ghép",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Recommended Next Test Card + Mascot
                state.recommendedTest?.let { rec ->
                    item(key = "recommended_next") {
                        val attempt = state.latestAttemptByKey[rec.examKey]
                        BentoCard(
                            onClick = {
                                haptics.lightTap()
                                viewModel.selectTest(rec.testNumber)
                                pendingInfoConfig = viewModel.buildSingleLaunchConfig(rec)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Đề gợi ý tiếp theo",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    StatusBadgePill(attempt = attempt)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DuiMascotView(
                                        state = MascotState(
                                            mood = if (state.selectedTrack.isHighLevel) MascotMood.SMART else MascotMood.INQUISITIVE,
                                            level = if (state.selectedTrack.isHighLevel) MascotLevel.ADVANCED else MascotLevel.INTERMEDIATE,
                                            badgeOverride = state.selectedTrack.shortLabel,
                                            motionLevel = MascotMotionLevel.EXPRESSIVE,
                                            action = MascotAction.EXAM_CHEER,
                                            actionTriggerKey = 1
                                        ),
                                        size = 56.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${rec.title} — ${rec.topicTitleVi}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = rec.spec.structureSummaryVi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "catalog_header") {
                    Text(
                        text = "Danh sách 50 đề ${state.selectedTrack.labelVi} ${state.selectedSkill.labelVi}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(state.catalog, key = { it.examKey }) { item ->
                    val isSelected = item.testNumber == state.selectedTestNumber
                    val isExpanded = item.testNumber == state.expandedTestNumber
                    val attempt = state.latestAttemptByKey[item.examKey]

                    ExamCatalogRow(
                        item = item,
                        attempt = attempt,
                        isSelected = isSelected,
                        isExpanded = isExpanded,
                        onSelectAndOpenInfo = {
                            haptics.lightTap()
                            viewModel.selectTest(item.testNumber)
                            pendingInfoConfig = viewModel.buildSingleLaunchConfig(item)
                        },
                        onToggleExpand = {
                            haptics.lightTap()
                            viewModel.selectTest(item.testNumber)
                            viewModel.toggleExpandTest(item.testNumber)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamCatalogRow(
    item: ExamCatalogItem,
    attempt: ExamAttemptEntity?,
    isSelected: Boolean,
    isExpanded: Boolean,
    onSelectAndOpenInfo: () -> Unit,
    onToggleExpand: () -> Unit
) {
    Surface(
        onClick = onSelectAndOpenInfo,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                        StatusBadgePill(attempt = attempt)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.topicTitleVi,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.spec.structureSummaryVi,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = onToggleExpand) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Thu gọn mô tả" else "Xem mô tả"
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    Text(
                        text = item.descriptionVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(attempt: ExamAttemptEntity?) {
    val semantic = EnziiTheme.semanticColors
    val bg = if (attempt != null) semantic.successContainer else MaterialTheme.colorScheme.surfaceVariant
    val fg = if (attempt != null) semantic.onSuccessContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = attempt?.bandOrScoreLabel ?: "Chưa làm",
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamInfoBottomSheet(
    config: ExamLaunchConfig,
    latestAttempt: ExamAttemptEntity?,
    onDismiss: () -> Unit,
    onConfirmStart: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DuiMascotView(
                    state = MascotState(
                        mood = if (config.track.isHighLevel) MascotMood.SMART else MascotMood.FOCUSED,
                        level = if (config.track.isHighLevel) MascotLevel.ADVANCED else MascotLevel.INTERMEDIATE,
                        badgeOverride = config.track.shortLabel,
                        action = MascotAction.STUDY_START,
                        actionTriggerKey = 1
                    ),
                    size = 56.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${config.track.labelVi} • ${config.skills.joinToString(", ") { it.labelVi }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${config.durationMinutes} phút chuẩn quốc tế",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Quiz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = config.officialQuestionsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            latestAttempt?.let { prev ->
                val semantic = EnziiTheme.semanticColors
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = semantic.successContainer.copy(alpha = 0.8f)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = semantic.onSuccessContainer, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Lần làm gần nhất: ${prev.bandOrScoreLabel} (${prev.correctCount}/${prev.totalQuestions})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = semantic.onSuccessContainer
                        )
                    }
                }
            }

            Text(
                text = config.descriptionVi,
                style = MaterialTheme.typography.bodyMedium
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "Lưu ý phòng thi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    config.instructionsVi.forEach { note ->
                        Text(
                            text = "• $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Button(
                onClick = onConfirmStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Bắt đầu thi", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullTestConfigDialog(
    track: ExamTrack,
    onDismiss: () -> Unit,
    onStartFullTest: (skills: List<ExamSkill>, testNumber: Int) -> Unit
) {
    var allFourMode by remember { mutableStateOf(true) }
    var selectedSkills by remember { mutableStateOf(ExamSkill.entries.toSet()) }
    var selectedTestNum by remember { mutableIntStateOf(1) }

    val activeSkills = remember(allFourMode, selectedSkills) {
        if (allFourMode) ExamSkill.entries.toList()
        else ExamSkill.entries.filter { it in selectedSkills }.ifEmpty { listOf(ExamSkill.READING) }
    }
    val specs = activeSkills.map { it to ExamStandards.specFor(track, it) }
    val totalMinutes = specs.sumOf { it.second.durationMinutes }
    val totalQuestions = specs.sumOf { it.second.officialQuestionsCount }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cấu hình Full Test • ${track.labelVi}",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Chọn thi đủ 4 kỹ năng hoặc ghép kỹ năng:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = allFourMode,
                        onClick = {
                            allFourMode = true
                            selectedSkills = ExamSkill.entries.toSet()
                        },
                        label = { Text("Đủ 4 kỹ năng chuẩn") }
                    )
                    FilterChip(
                        selected = !allFourMode,
                        onClick = { allFourMode = false },
                        label = { Text("Tự chọn kỹ năng") }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExamSkill.entries.forEach { skill ->
                        val spec = ExamStandards.specFor(track, skill)
                        val checked = skill in activeSkills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                enabled = !allFourMode,
                                onCheckedChange = { isChecked ->
                                    val next = if (isChecked) {
                                        selectedSkills + skill
                                    } else {
                                        (selectedSkills - skill).ifEmpty { setOf(skill) }
                                    }
                                    selectedSkills = next
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = skill.labelVi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = spec.structureSummaryVi,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Chọn bộ đề:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 2, 5, 10, 25, 50).forEach { num ->
                        FilterChip(
                            selected = selectedTestNum == num,
                            onClick = { selectedTestNum = num },
                            label = { Text("Test ${num.toString().padStart(2, '0')}") }
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Tổng dự kiến: ${activeSkills.size} kỹ năng • $totalQuestions câu/phần • $totalMinutes phút",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStartFullTest(activeSkills, selectedTestNum) }) {
                Text("Xem thông tin đề")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
