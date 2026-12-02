package com.enziidict.app.feature.grammar

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import com.enziidict.app.ui.components.BentoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    viewModel: GrammarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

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
                    val active = state.activeTopic
                    if (active == null) {
                        Text("Ngữ pháp trọng tâm", fontWeight = FontWeight.ExtraBold)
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
                                text = "${active.levelBadge} • ${GrammarCategory.labelForCode(active.category)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (state.activeTopic != null) {
                                viewModel.closeTopic()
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
                    if (state.activeTopic == null && state.topics.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "${state.completedTopicsCount}/${state.topics.size} chủ điểm",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val activeTopic = state.activeTopic
        if (activeTopic == null) {
            GrammarTopicCatalog(
                state = state,
                onSelectCategory = viewModel::selectCategory,
                onOpenTopic = viewModel::openTopic,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            GrammarTopicDetail(
                topic = activeTopic,
                state = state,
                onSwitchTab = viewModel::switchTab,
                onSpeakExample = viewModel::speakExample,
                onSubmitMcq = viewModel::submitMcq,
                onUpdateFillBlank = viewModel::updateFillBlankInput,
                onSubmitFillBlank = viewModel::submitFillBlank,
                onTapWordBank = viewModel::tapWordOrderBankToken,
                onRemoveWordPlaced = viewModel::removeWordOrderPlacedAt,
                onResetWordOrder = viewModel::resetWordOrder,
                onSubmitWordOrder = viewModel::submitWordOrder,
                onResetPractice = viewModel::resetPracticeSession,
                onRequestAiExplain = viewModel::requestAiExplanation,
                onGenerateExtraAi = viewModel::generateExtraExercisesWithAi,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
private fun GrammarTopicCatalog(
    state: GrammarUiState,
    onSelectCategory: (GrammarCategory) -> Unit,
    onOpenTopic: (GrammarTopic) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(GrammarCategory.entries) { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                    label = { Text(category.labelVi, fontWeight = FontWeight.SemiBold) }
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
            items(state.filteredTopics, key = { it.id }) { topic ->
                GrammarTopicCard(
                    topic = topic,
                    progress = state.progressByTopicId[topic.id],
                    onClick = { onOpenTopic(topic) }
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun GrammarTopicCard(
    topic: GrammarTopic,
    progress: GrammarProgressEntity?,
    onClick: () -> Unit
) {
    val totalEx = (progress?.totalExercises ?: topic.exercises.size).coerceAtLeast(1)
    val correct = progress?.correctCount ?: 0
    val ratio = (correct.toFloat() / totalEx.toFloat()).coerceIn(0f, 1f)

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
                            text = topic.levelBadge,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = GrammarCategory.labelForCode(topic.category),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (progress?.isCompleted == true) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFD8F5E3)
                    ) {
                        Text(
                            text = "$correct/$totalEx đúng",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0D6832)
                        )
                    }
                }
            }

            Text(
                text = topic.titleVi,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = topic.summaryVi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun GrammarTopicDetail(
    topic: GrammarTopic,
    state: GrammarUiState,
    onSwitchTab: (GrammarDetailTab) -> Unit,
    onSpeakExample: (String) -> Unit,
    onSubmitMcq: (GrammarExercise, Int) -> Unit,
    onUpdateFillBlank: (String, String) -> Unit,
    onSubmitFillBlank: (GrammarExercise) -> Unit,
    onTapWordBank: (String, Int) -> Unit,
    onRemoveWordPlaced: (String, Int) -> Unit,
    onResetWordOrder: (String) -> Unit,
    onSubmitWordOrder: (GrammarExercise) -> Unit,
    onResetPractice: () -> Unit,
    onRequestAiExplain: (GrammarExercise) -> Unit,
    onGenerateExtraAi: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        TabRow(selectedTabIndex = state.activeTab.ordinal) {
            GrammarDetailTab.entries.forEach { tab ->
                Tab(
                    selected = state.activeTab == tab,
                    onClick = { onSwitchTab(tab) },
                    text = { Text(tab.labelVi, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (state.activeTab) {
            GrammarDetailTab.THEORY -> {
                GrammarTheoryTab(
                    topic = topic,
                    onSpeakExample = onSpeakExample,
                    onGoToPractice = { onSwitchTab(GrammarDetailTab.PRACTICE) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            GrammarDetailTab.PRACTICE -> {
                GrammarPracticeTab(
                    state = state,
                    onSubmitMcq = onSubmitMcq,
                    onUpdateFillBlank = onUpdateFillBlank,
                    onSubmitFillBlank = onSubmitFillBlank,
                    onTapWordBank = onTapWordBank,
                    onRemoveWordPlaced = onRemoveWordPlaced,
                    onResetWordOrder = onResetWordOrder,
                    onSubmitWordOrder = onSubmitWordOrder,
                    onResetPractice = onResetPractice,
                    onRequestAiExplain = onRequestAiExplain,
                    onGenerateExtraAi = onGenerateExtraAi,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun GrammarTheoryTab(
    topic: GrammarTopic,
    onSpeakExample: (String) -> Unit,
    onGoToPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BentoCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Khi nào dùng?",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                topic.usageSituations.forEach { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Formula highlight box
        BentoCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Công thức trọng tâm",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                topic.formulas.forEach { formula ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = formula,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bilingual Examples
        BentoCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ví dụ song ngữ",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                topic.examples.forEachIndexed { idx, ex ->
                    if (idx > 0) HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = ex.en,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = ex.vi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { onSpeakExample(ex.en) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Nghe ví dụ",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Common Mistakes Box (Sai vs Đúng)
        if (topic.commonMistakes.isNotEmpty()) {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Lỗi thường gặp (Sai vs. Đúng)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    topic.commonMistakes.forEach { mistake ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = "Sai",
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = mistake.wrongEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF991B1B)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Đúng",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = mistake.rightEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0D6832)
                                    )
                                }
                                Text(
                                    text = "Lưu ý: ${mistake.noteVi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onGoToPractice,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Chuyển sang Thực hành (${topic.exercises.size} bài)")
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrammarPracticeTab(
    state: GrammarUiState,
    onSubmitMcq: (GrammarExercise, Int) -> Unit,
    onUpdateFillBlank: (String, String) -> Unit,
    onSubmitFillBlank: (GrammarExercise) -> Unit,
    onTapWordBank: (String, Int) -> Unit,
    onRemoveWordPlaced: (String, Int) -> Unit,
    onResetWordOrder: (String) -> Unit,
    onSubmitWordOrder: (GrammarExercise) -> Unit,
    onResetPractice: () -> Unit,
    onRequestAiExplain: (GrammarExercise) -> Unit,
    onGenerateExtraAi: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val exercises = state.allActiveExercises
    val answeredCount = state.submittedResults.size
    val correctCount = state.submittedResults.values.count { it.isCorrect }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Practice Progress Header
        BentoCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Đã làm $answeredCount/${exercises.size} câu • Đúng $correctCount câu",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Trả lời từng câu để xem giải thích chi tiết ngay lập tức",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onResetPractice) {
                    Icon(Icons.Default.Refresh, contentDescription = "Làm lại từ đầu")
                }
            }
        }

        exercises.forEachIndexed { index, exercise ->
            val submitted = state.submittedResults[exercise.id]
            val aiState = state.aiExplanations[exercise.id]

            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val typeLabel = when (exercise.exerciseType) {
                            GrammarExerciseType.MCQ -> "Trắc nghiệm"
                            GrammarExerciseType.FILL_BLANK -> "Điền từ / Chia động từ"
                            GrammarExerciseType.WORD_ORDER -> "Sắp xếp câu"
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Câu ${index + 1} • $typeLabel",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        if (exercise.isAiGenerated) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "AI sinh thêm",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text(
                        text = exercise.prompt,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    when (exercise.exerciseType) {
                        GrammarExerciseType.MCQ -> {
                            val selected = state.mcqSelections[exercise.id]
                            exercise.options.forEachIndexed { optIdx, optText ->
                                val isSelected = selected == optIdx
                                val isCorrectOpt = optIdx == exercise.correctIndex
                                val bg = when {
                                    submitted == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    isCorrectOpt -> Color(0xFFD8F5E3)
                                    isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                }
                                Surface(
                                    onClick = { onSubmitMcq(exercise, optIdx) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = if (submitted != null && isCorrectOpt) {
                                        BorderStroke(1.5.dp, Color(0xFF16A34A))
                                    } else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${('A' + optIdx)}. $optText",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (submitted != null && (isCorrectOpt || isSelected)) {
                                            FontWeight.SemiBold
                                        } else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        GrammarExerciseType.FILL_BLANK -> {
                            if (exercise.hintVi.isNotBlank()) {
                                Text(
                                    text = "Gợi ý: ${exercise.hintVi}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val inputText = state.fillBlankInputs[exercise.id].orEmpty()
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { onUpdateFillBlank(exercise.id, it) },
                                enabled = submitted == null,
                                label = { Text("Nhập đáp án của bạn") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (submitted == null) {
                                Button(
                                    onClick = { onSubmitFillBlank(exercise) },
                                    enabled = inputText.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Kiểm tra đáp án")
                                }
                            }
                        }

                        GrammarExerciseType.WORD_ORDER -> {
                            val selectedIndices = state.wordOrderSelections[exercise.id].orEmpty()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (selectedIndices.isEmpty()) {
                                    Text(
                                        text = "Chạm các từ bên dưới theo đúng thứ tự để ghép câu...",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    FlowRow(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        selectedIndices.forEachIndexed { pos, bankIdx ->
                                            val word = exercise.scrambledWords.getOrNull(bankIdx).orEmpty()
                                            Surface(
                                                onClick = { onRemoveWordPlaced(exercise.id, pos) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = word,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (submitted == null) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    exercise.scrambledWords.forEachIndexed { bankIdx, word ->
                                        val isUsed = bankIdx in selectedIndices
                                        Surface(
                                            onClick = { if (!isUsed) onTapWordBank(exercise.id, bankIdx) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isUsed) {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                if (isUsed) {
                                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                                } else {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                }
                                            )
                                        ) {
                                            Text(
                                                text = word,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isUsed) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onResetWordOrder(exercise.id) },
                                        enabled = selectedIndices.isNotEmpty(),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Đặt lại")
                                    }
                                    Button(
                                        onClick = { onSubmitWordOrder(exercise) },
                                        enabled = selectedIndices.isNotEmpty(),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Text("Kiểm tra câu")
                                    }
                                }
                            }
                        }
                    }

                    // Immediate right/wrong explanation box
                    if (submitted != null) {
                        val expectedDisplay = when (exercise.exerciseType) {
                            GrammarExerciseType.MCQ -> exercise.options.getOrNull(exercise.correctIndex).orEmpty()
                            GrammarExerciseType.FILL_BLANK -> exercise.acceptedAnswers.firstOrNull().orEmpty()
                            GrammarExerciseType.WORD_ORDER -> exercise.correctSentence
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (submitted.isCorrect) Color(0xFFD8F5E3) else Color(0xFFFEE2E2),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (submitted.isCorrect) {
                                        "Chính xác!"
                                    } else {
                                        "Chưa chính xác • Đáp án đúng: $expectedDisplay"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (submitted.isCorrect) Color(0xFF0D6832) else Color(0xFF991B1B)
                                )
                                Text(
                                    text = exercise.explanationVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Optional AI Explanation trigger when API key is configured
                        if (state.hasAiKey) {
                            if (aiState == null || (!aiState.isLoading && aiState.explanationVi == null)) {
                                OutlinedButton(
                                    onClick = { onRequestAiExplain(exercise) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Giải thích thêm với AI")
                                }
                            }

                            if (aiState?.isLoading == true) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("AI đang phân tích chi tiết...", style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            aiState?.explanationVi?.let { aiExp ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Lightbulb,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Gia sư AI giải thích:",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(aiExp, style = MaterialTheme.typography.bodySmall)
                                        if (!aiState.memoryTipVi.isNullOrBlank()) {
                                            Text(
                                                text = "Mẹo nhớ: ${aiState.memoryTipVi}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }

                            aiState?.errorVi?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom AI Generate Extra Exercises or subtle offline tip
        if (state.hasAiKey) {
            FilledTonalButton(
                onClick = onGenerateExtraAi,
                enabled = !state.isGeneratingExtra,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isGeneratingExtra) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Đang tạo thêm câu luyện tập...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sinh thêm câu luyện tập với AI")
                }
            }
            state.generateErrorVi?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bạn có thể thêm Gemini API Key để mở khóa Giải thích AI & Sinh thêm bài tập.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenSettings) {
                        Text("Cài đặt")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}
