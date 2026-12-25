package com.enziidict.app.feature.mistakes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.rememberEnziiSoundEffects
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.data.local.entity.MistakeItemEntity
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics
import com.enziidict.app.ui.theme.EnziiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MistakesScreen(
    onBack: () -> Unit,
    viewModel: MistakesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    val sfx = rememberEnziiSoundEffects()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.closeReview()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.outcomeSequence) {
        if (state.outcomeSequence > 0) {
            if (state.reviewWasCorrect == true) sfx.playCorrect() else sfx.playWrong()
        }
    }

    BackHandler(enabled = state.activeReviewItem != null) {
        viewModel.closeReview()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.activeReviewItem != null) "Ôn lỗi sai" else "Sổ tay lỗi sai",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (state.activeReviewItem != null) viewModel.closeReview() else onBack()
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (state.activeReviewItem == null && state.allMistakes.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = "${state.allMistakes.size} lỗi",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val active = state.activeReviewItem
        if (active != null) {
            MistakeReviewWorkspace(
                item = active,
                state = state,
                onInputChange = viewModel::updateReviewInput,
                onSubmit = {
                    haptics.lightTap()
                    viewModel.submitReviewAnswer()
                },
                onReveal = viewModel::revealAndKeep,
                onMarkResolved = {
                    haptics.confirm()
                    viewModel.markActiveResolved()
                },
                onNext = viewModel::nextReviewItem,
                onSpeak = viewModel::speakExpected,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            MistakeListContent(
                state = state,
                onSelectSkill = viewModel::selectSkillFilter,
                onStartQuickReview = {
                    haptics.confirm()
                    viewModel.startQuickReview()
                },
                onOpenItem = viewModel::startReview,
                onDelete = viewModel::deleteMistake,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
private fun MistakeListContent(
    state: MistakesUiState,
    onSelectSkill: (MistakeSourceSkill?) -> Unit,
    onStartQuickReview: () -> Unit,
    onOpenItem: (MistakeItemEntity) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedSkill == null,
                    onClick = { onSelectSkill(null) },
                    label = { Text("Tất cả") }
                )
            }
            items(MistakeSourceSkill.entries, key = { it.code }) { skill ->
                FilterChip(
                    selected = state.selectedSkill == skill,
                    onClick = { onSelectSkill(if (state.selectedSkill == skill) null else skill) },
                    label = { Text(skill.labelVi) }
                )
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }

        val items = state.filteredMistakes
        if (items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DuiMascotView(
                    state = MascotState(
                        mood = MascotMood.HAPPY,
                        motionLevel = MascotMotionLevel.EXPRESSIVE,
                        action = MascotAction.CELEBRATE_JUMP,
                        actionTriggerKey = 1
                    ),
                    size = 96.dp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Không có lỗi nào cần ôn",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Button(
                    onClick = onStartQuickReview,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ôn nhanh (${items.size} câu)", fontWeight = FontWeight.Bold)
                }
            }

            items(items, key = { it.id }) { mistake ->
                MistakeItemCard(
                    item = mistake,
                    onClick = { onOpenItem(mistake) },
                    onDelete = { onDelete(mistake.id) }
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MistakeItemCard(
    item: MistakeItemEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val skill = MistakeSourceSkill.fromCode(item.sourceSkill)
    val semantic = EnziiTheme.semanticColors
    BentoCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            text = skill.labelVi,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = semantic.warningContainer
                    ) {
                        Text(
                            text = "Sai ${item.wrongCount}x",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = semantic.onWarningContainer
                        )
                    }
                    if (item.consecutiveCorrect > 0) {
                        Text(
                            text = "${item.consecutiveCorrect}/${MistakeRepository.RESOLVE_STREAK_REQUIRED} đúng",
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.onSuccessContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = item.promptText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Xóa",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MistakeReviewWorkspace(
    item: MistakeItemEntity,
    state: MistakesUiState,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onReveal: () -> Unit,
    onMarkResolved: () -> Unit,
    onNext: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val skill = MistakeSourceSkill.fromCode(item.sourceSkill)
    val semantic = EnziiTheme.semanticColors
    LazyColumn(
        modifier = modifier.imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = skill.labelVi,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "${item.consecutiveCorrect}/${MistakeRepository.RESOLVE_STREAK_REQUIRED}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Text(
                        text = item.promptText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (!state.reviewSubmitted) {
                        OutlinedTextField(
                            value = state.reviewInput,
                            onValueChange = onInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Gõ lại đáp án đúng...") },
                            singleLine = false,
                            maxLines = 3,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onSubmit,
                                enabled = state.reviewInput.isNotBlank(),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Kiểm tra", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onReveal,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Xem")
                            }
                        }
                    } else {
                        val isOk = state.reviewWasCorrect == true
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isOk) semantic.successContainer else semantic.errorSoftContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isOk) "Chính xác!" else "Đáp án đúng:",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOk) semantic.onSuccessContainer else semantic.onErrorSoftContainer
                                    )
                                    IconButton(onClick = { onSpeak(item.expectedAnswer) }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Nghe phát âm",
                                            tint = if (isOk) semantic.onSuccessContainer else semantic.onErrorSoftContainer
                                        )
                                    }
                                }
                                Text(
                                    text = item.expectedAnswer,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isOk) semantic.onSuccessContainer else semantic.onErrorSoftContainer
                                )
                                if (item.explanationVi.isNotBlank()) {
                                    Text(
                                        text = item.explanationVi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isOk) semantic.onSuccessContainer else semantic.onErrorSoftContainer
                                    )
                                }
                            }
                        }

                        state.statusMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNext,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Câu tiếp theo", fontWeight = FontWeight.Bold)
                            }
                            if (!state.reviewJustResolved) {
                                TextButton(onClick = onMarkResolved) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Đã thuộc")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
