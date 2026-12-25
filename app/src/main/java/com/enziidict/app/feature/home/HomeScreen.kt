package com.enziidict.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.database.FocusLockEvaluation
import com.enziidict.app.core.database.FocusLockStatus
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.rememberEnziiHaptics
import com.enziidict.app.ui.theme.EnziiTheme
import com.enziidict.app.ui.theme.StreakAmber
import com.enziidict.app.ui.theme.StreakCoral

@Composable
fun HomeScreen(
    onOpenSrs: () -> Unit,
    onOpenReading: () -> Unit,
    onOpenTranslate: () -> Unit = {},
    onOpenListening: () -> Unit = {},
    onOpenWriting: () -> Unit = {},
    onOpenGrammar: () -> Unit = {},
    onOpenShadowing: () -> Unit = {},
    onOpenMistakes: () -> Unit = {},
    onOpenHandsFree: () -> Unit = {},
    onOpenExamHub: (ExamTrack?, ExamSkill?) -> Unit = { _, _ -> },
    onOpenFocusLock: () -> Unit = {},
    onOpenLearningSummary: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    hasAppUpdate: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    val preferredTrack = ExamTrack.fromGoalTrack(state.goalTrack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Minimalist Header
        MinimalHomeHeader(
            state = state,
            hasAppUpdate = hasAppUpdate,
            onOpenSummary = {
                haptics.lightTap()
                onOpenLearningSummary()
            },
            onOpenSettings = {
                haptics.lightTap()
                onOpenSettings()
            }
        )

        // 2. Top Featured Action Card: Luyện thi
        BentoCard(
            onClick = {
                haptics.confirm()
                onOpenExamHub(preferredTrack, null)
            },
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DuiMascotView(
                    state = MascotState(
                        mood = MascotMood.SMART,
                        level = state.mascotLevel,
                        motionLevel = MascotMotionLevel.EXPRESSIVE,
                        action = MascotAction.EXAM_CHEER,
                        actionTriggerKey = 1
                    ),
                    size = 54.dp
                )
                Icon(
                    imageVector = Icons.Default.Quiz,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "Luyện thi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 3. Focus App Lock Card
        FocusLockCompactCard(
            evaluation = state.focusEvaluation,
            onClick = {
                haptics.lightTap()
                onOpenFocusLock()
            }
        )

        // 3b. Quick Tools: Smart Mistake Notebook + Hands-Free Audio
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeSkillGridCard(
                item = SkillGridItem(
                    title = if (state.activeMistakeCount > 0) {
                        "Ôn lỗi sai (${state.activeMistakeCount})"
                    } else {
                        "Ôn lỗi sai"
                    },
                    icon = Icons.Default.HistoryEdu,
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                    iconTint = MaterialTheme.colorScheme.error,
                    onClick = {
                        haptics.lightTap()
                        onOpenMistakes()
                    }
                ),
                modifier = Modifier.weight(1f)
            )
            HomeSkillGridCard(
                item = SkillGridItem(
                    title = "Nghe rảnh tay",
                    icon = Icons.Default.Headphones,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = {
                        haptics.lightTap()
                        onOpenHandsFree()
                    }
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // 4. 2-Column Skill & Function Grid (title-only cards, zero notes)
        val gridTiles = listOf(
            SkillGridItem(
                title = "Luyện nói Shadowing",
                icon = Icons.Default.Hearing,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                iconTint = MaterialTheme.colorScheme.secondary,
                onClick = {
                    haptics.lightTap()
                    onOpenShadowing()
                }
            ),
            SkillGridItem(
                title = "Từ vựng Flashcard",
                icon = Icons.Default.Style,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                iconTint = MaterialTheme.colorScheme.tertiary,
                onClick = {
                    haptics.lightTap()
                    onOpenSrs()
                }
            ),
            SkillGridItem(
                title = "Luyện đọc",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = {
                    haptics.lightTap()
                    onOpenReading()
                }
            ),
            SkillGridItem(
                title = "Luyện viết",
                icon = Icons.Default.EditNote,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                iconTint = MaterialTheme.colorScheme.primary,
                onClick = {
                    haptics.lightTap()
                    onOpenWriting()
                }
            ),
            SkillGridItem(
                title = "Ngữ pháp",
                icon = Icons.Default.Spellcheck,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                iconTint = MaterialTheme.colorScheme.secondary,
                onClick = {
                    haptics.lightTap()
                    onOpenGrammar()
                }
            ),
            SkillGridItem(
                title = "Luyện nghe",
                icon = Icons.Default.Headphones,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                iconTint = MaterialTheme.colorScheme.tertiary,
                onClick = {
                    haptics.lightTap()
                    onOpenListening()
                }
            )
        )

        gridTiles.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { tile ->
                    HomeSkillGridCard(
                        item = tile,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

private data class SkillGridItem(
    val title: String,
    val icon: ImageVector,
    val containerColor: Color,
    val iconTint: Color,
    val onClick: () -> Unit
)

@Composable
private fun HomeSkillGridCard(
    item: SkillGridItem,
    modifier: Modifier = Modifier
) {
    BentoCard(
        onClick = item.onClick,
        modifier = modifier.height(106.dp),
        cornerRadius = 20.dp,
        containerColor = item.containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.iconTint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MinimalHomeHeader(
    state: HomeUiState,
    hasAppUpdate: Boolean,
    onOpenSummary: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DuiMascotView(
                state = MascotState(
                    mood = if (state.studiedToday) MascotMood.HAPPY else MascotMood.INQUISITIVE,
                    level = state.mascotLevel,
                    motionLevel = MascotMotionLevel.EXPRESSIVE,
                    action = MascotAction.WELCOME_WAVE,
                    actionTriggerKey = 1
                ),
                size = 52.dp,
                onClick = onOpenSummary
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Enzii Dict",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onOpenSummary,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = StreakCoral,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${state.streakDays} ngày",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenSummary,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = StreakAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${state.xpToday} XP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }

        IconButton(onClick = onOpenSettings) {
            BadgedBox(
                badge = {
                    if (hasAppUpdate) {
                        Badge()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Cài đặt"
                )
            }
        }
    }
}

@Composable
private fun FocusLockCompactCard(
    evaluation: FocusLockEvaluation?,
    onClick: () -> Unit
) {
    val status = evaluation?.status ?: FocusLockStatus.DISABLED
    val isUnlocked = status == FocusLockStatus.UNLOCKED_BY_GOAL
    val statusLabel = when (status) {
        FocusLockStatus.DISABLED -> "Chưa bật"
        FocusLockStatus.LOCKING -> "Đang khóa"
        FocusLockStatus.UNLOCKED_BY_GOAL -> "Đã mở khóa"
        FocusLockStatus.EMERGENCY_UNLOCKED -> "Khẩn cấp"
    }
    val semantic = EnziiTheme.semanticColors
    val statusBg = when (status) {
        FocusLockStatus.UNLOCKED_BY_GOAL -> semantic.successContainer
        FocusLockStatus.LOCKING -> MaterialTheme.colorScheme.errorContainer
        FocusLockStatus.EMERGENCY_UNLOCKED -> MaterialTheme.colorScheme.tertiaryContainer
        FocusLockStatus.DISABLED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val statusFg = when (status) {
        FocusLockStatus.UNLOCKED_BY_GOAL -> semantic.onSuccessContainer
        FocusLockStatus.LOCKING -> MaterialTheme.colorScheme.onErrorContainer
        FocusLockStatus.EMERGENCY_UNLOCKED -> MaterialTheme.colorScheme.onTertiaryContainer
        FocusLockStatus.DISABLED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isUnlocked || status == FocusLockStatus.DISABLED) {
                        Icons.Default.LockOpen
                    } else {
                        Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Focus App Lock",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = statusBg
            ) {
                Text(
                    text = statusLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusFg
                )
            }
        }
    }
}
