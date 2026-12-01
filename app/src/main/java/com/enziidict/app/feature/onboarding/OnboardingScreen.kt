package com.enziidict.app.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.model.LearningGoalDefaults
import com.enziidict.app.core.model.LearningGoalTrack
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotLevel
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    isReconfiguring: Boolean = false,
    onCompleted: (openFocusLockSetup: Boolean) -> Unit,
    onCancel: () -> Unit = { onCompleted(false) },
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()

    val mascotMood = when (state.currentStep) {
        0 -> if (state.selectedTrack.isHighLevel) MascotMood.SMART else MascotMood.INQUISITIVE
        1 -> MascotMood.FOCUSED
        else -> if (state.wantFocusLock) MascotMood.SMART else MascotMood.HAPPY
    }
    val mascotLevel = if (state.selectedTrack.isHighLevel) MascotLevel.ADVANCED else MascotLevel.INTERMEDIATE
    val mascotBubble = when (state.currentStep) {
        0 -> state.selectedTrack.duiBubbleVi
        1 -> LearningGoalDefaults.commitmentBubbleVi(state.selectedMinutes, state.selectedCards)
        else -> if (state.wantFocusLock) {
            "Quá kỷ luật! Khóa tạm app gây xao nhãng cho tới khi xong ${state.selectedMinutes} phút hoặc ${state.selectedCards} thẻ nhé!"
        } else {
            "Không sao cả! Bạn có thể bật Focus App Lock bất cứ lúc nào trong Trang chủ hoặc Cài đặt."
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lộ trình học (${state.currentStep + 1}/3)",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    if (state.currentStep > 0 || isReconfiguring) {
                        IconButton(
                            onClick = {
                                haptics.lightTap()
                                if (state.currentStep > 0) {
                                    viewModel.previousStep()
                                } else {
                                    onCancel()
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            haptics.lightTap()
                            if (isReconfiguring) {
                                onCancel()
                            } else {
                                viewModel.skipWithDefaults { onCompleted(false) }
                            }
                        },
                        enabled = !state.isSaving
                    ) {
                        Text(if (isReconfiguring) "Đóng" else "Bỏ qua")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LinearProgressIndicator(
                progress = { (state.currentStep + 1) / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            DuiMascotView(
                state = MascotState(mood = mascotMood, level = mascotLevel),
                size = 66.dp,
                messageBubble = mascotBubble,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedContent(
                targetState = state.currentStep,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    fadeIn(tween(180)).togetherWith(fadeOut(tween(120)))
                },
                label = "onboarding_step_content"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (step) {
                        0 -> StepOneGoalTrack(
                            selectedTrack = state.selectedTrack,
                            onSelectTrack = { track ->
                                haptics.lightTap()
                                viewModel.selectTrack(track)
                            }
                        )
                        1 -> StepTwoDailyCommitment(
                            selectedMinutes = state.selectedMinutes,
                            selectedCards = state.selectedCards,
                            estimatedDailyXpGoal = state.estimatedDailyXpGoal,
                            onSelectMinutes = { mins ->
                                haptics.lightTap()
                                viewModel.selectMinutes(mins)
                            },
                            onSelectCards = { cards ->
                                haptics.lightTap()
                                viewModel.selectCards(cards)
                            }
                        )
                        else -> StepThreeFocusLock(
                            selectedMinutes = state.selectedMinutes,
                            selectedCards = state.selectedCards,
                            wantFocusLock = state.wantFocusLock,
                            onSelectFocusLock = { want ->
                                haptics.lightTap()
                                viewModel.selectFocusLock(want)
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.currentStep > 0) {
                    OutlinedButton(
                        onClick = {
                            haptics.lightTap()
                            viewModel.previousStep()
                        },
                        enabled = !state.isSaving,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Quay lại")
                    }
                }

                Button(
                    onClick = {
                        haptics.confirm()
                        if (state.currentStep < 2) {
                            viewModel.nextStep()
                        } else {
                            viewModel.completeSetup(
                                openFocusLockSetup = state.wantFocusLock,
                                onFinished = onCompleted
                            )
                        }
                    },
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .weight(if (state.currentStep > 0) 1.5f else 1f)
                        .height(50.dp)
                ) {
                    Text(
                        text = when {
                            state.currentStep < 2 -> "Tiếp tục"
                            state.wantFocusLock -> "Lưu & Thiết lập Focus Lock"
                            else -> "Hoàn tất & Vào học ngay"
                        },
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (state.currentStep < 2) {
                            Icons.AutoMirrored.Filled.ArrowForward
                        } else {
                            Icons.Default.CheckCircle
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepOneGoalTrack(
    selectedTrack: LearningGoalTrack,
    onSelectTrack: (LearningGoalTrack) -> Unit
) {
    Text(
        text = "Bước 1 • Mục tiêu & Trình độ của bạn",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold
    )
    Text(
        text = "Enzii Dict sẽ ưu tiên gợi ý chủ đề Flashcard & lộ trình sát trình độ này nhất trên Trang chủ.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    LearningGoalTrack.entries.forEach { track ->
        val selected = track == selectedTrack
        Surface(
            onClick = { onSelectTrack(track) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                }
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = track.badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.titleVi,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = track.subtitleVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepTwoDailyCommitment(
    selectedMinutes: Int,
    selectedCards: Int,
    estimatedDailyXpGoal: Int,
    onSelectMinutes: (Int) -> Unit,
    onSelectCards: (Int) -> Unit
) {
    Text(
        text = "Bước 2 • Cam kết mỗi ngày",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold
    )
    Text(
        text = "Chọn thời lượng vừa sức để duy trì chuỗi Streak đều đặn. Mục tiêu này sẽ đồng bộ với thanh tiến độ và Focus App Lock.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Thời gian học mỗi ngày",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearningGoalDefaults.STUDY_MINUTES_OPTIONS.forEach { mins ->
                    FilterChip(
                        selected = selectedMinutes == mins,
                        onClick = { onSelectMinutes(mins) },
                        label = {
                            Text(
                                text = "$mins phút / ngày",
                                fontWeight = if (selectedMinutes == mins) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }
    }

    BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Mục tiêu thẻ ôn mỗi ngày (SRS)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LearningGoalDefaults.DAILY_CARDS_OPTIONS.forEach { cards ->
                    FilterChip(
                        selected = selectedCards == cards,
                        onClick = { onSelectCards(cards) },
                        label = {
                            Text(
                                text = "$cards thẻ",
                                fontWeight = if (selectedCards == cards) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    )
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Tóm tắt mục tiêu hằng ngày",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = "• Thời lượng: $selectedMinutes phút/ngày • Thẻ SRS: $selectedCards thẻ/ngày • Mục tiêu XP: $estimatedDailyXpGoal XP/ngày",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun StepThreeFocusLock(
    selectedMinutes: Int,
    selectedCards: Int,
    wantFocusLock: Boolean,
    onSelectFocusLock: (Boolean) -> Unit
) {
    Text(
        text = "Bước 3 • Kiểm soát xao nhãng (Tùy chọn)",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold
    )
    Text(
        text = "Bật Focus App Lock để tạm khóa mạng xã hội/game cho tới khi bạn hoàn thành $selectedMinutes phút học hoặc $selectedCards thẻ ôn trong ngày.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    FocusOptionCard(
        selected = wantFocusLock,
        icon = Icons.Default.Lock,
        title = "Có, bật Focus App Lock",
        subtitle = "Mở ngay bước chọn ứng dụng cần khóa & cấp quyền hỗ trợ tập trung.",
        onClick = { onSelectFocusLock(true) }
    )

    FocusOptionCard(
        selected = !wantFocusLock,
        icon = Icons.Default.LockOpen,
        title = "Để sau, vào học ngay",
        subtitle = "Không khóa ứng dụng lúc này. Bạn vẫn có thể bật lại bất cứ lúc nào từ Trang chủ hoặc Cài đặt.",
        onClick = { onSelectFocusLock(false) }
    )
}

@Composable
private fun FocusOptionCard(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
