package com.enziidict.app.feature.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.database.AchievementCelebrationUi
import com.enziidict.app.core.model.AchievementBadgeUi
import com.enziidict.app.core.model.AchievementCategory
import com.enziidict.app.data.local.dao.SavedWordWithEntry
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotLevel
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.PosPill
import com.enziidict.app.ui.components.rememberEnziiHaptics
import com.enziidict.app.ui.theme.EnziiTheme
import com.enziidict.app.ui.theme.StreakAmber
import com.enziidict.app.ui.theme.StreakCoral
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearningSummaryScreen(
    onBack: () -> Unit,
    viewModel: LearningSummaryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    var showShareDialog by remember { mutableStateOf(false) }
    var inspectedBadge by remember { mutableStateOf<AchievementBadgeUi?>(null) }

    val mascotLevel = MascotLevel.fromMasteredCount(state.masteredCount)
    val mascotMood = when {
        state.activeDaysInPeriod == 0 -> MascotMood.SLEEPY
        mascotLevel == MascotLevel.ADVANCED -> MascotMood.SMART
        else -> MascotMood.HAPPY
    }
    val mascotSummaryBubble = when (mascotMood) {
        MascotMood.SLEEPY -> "Chú Dúi hơi buồn ngủ rồi... Làm 1 lượt ôn SRS hoặc đọc bài song ngữ để thắp lại chuỗi nhé!"
        MascotMood.SMART -> "Đẳng cấp học giả! Bạn đã thành thạo ${state.masteredCount} từ và mở khóa ${state.unlockedBadgesCount}/${state.badges.size} huy hiệu."
        else -> "Tuyệt vời! Bạn đã học ${state.activeDaysInPeriod} ngày với điểm mạnh ${state.topStrength.skillNameVi}."
    }

    if (showShareDialog) {
        val shareData = ShareProgressCardData(
            headlineVi = "Hành trình tiếng Anh cùng Enzii Dict",
            subtitleVi = "Điểm mạnh nổi bật: ${state.topStrength.skillNameVi}",
            badgeTitleVi = state.badges.lastOrNull { it.isUnlocked }?.definition?.titleVi,
            streakDays = state.currentStreak,
            learnedWordsCount = state.learnedCount,
            totalXp = state.totalXpAllTime,
            unlockedBadgesCount = state.unlockedBadgesCount,
            totalBadgesCount = state.badges.size,
            dateLabel = LocalDate.now().toString()
        )
        ShareProgressPreviewDialog(
            cardData = shareData,
            onDismiss = { showShareDialog = false }
        )
    }

    inspectedBadge?.let { badge ->
        val celebration = AchievementCelebrationUi(
            definition = badge.definition,
            unlockedDate = badge.unlockedDate ?: LocalDate.now().toString(),
            currentStreak = state.currentStreak,
            learnedWordsCount = state.learnedCount,
            totalXp = state.totalXpAllTime,
            unlockedBadgesCount = state.unlockedBadgesCount,
            totalBadgesCount = state.badges.size
        )
        AchievementCelebrationDialog(
            celebration = celebration,
            onDismiss = { inspectedBadge = null },
            headlineOverride = "Huy hiệu đã chinh phục!"
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tổng kết & Huy hiệu",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            haptics.lightTap()
                            showShareDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Chia sẻ thẻ tiến độ")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DuiMascotView(
                state = MascotState(
                    mood = mascotMood,
                    level = mascotLevel,
                    motionLevel = MascotMotionLevel.EXPRESSIVE
                ),
                size = 72.dp,
                messageBubble = mascotSummaryBubble,
                modifier = Modifier.fillMaxWidth()
            )

            // Period switcher (Week / Month)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = {
                            haptics.lightTap()
                            viewModel.selectPeriod(period)
                        },
                        label = { Text(period.labelVi) }
                    )
                }
            }

            // Row 1 KPI: Streak + Mastered Words
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryKpiTile(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    title = "Chuỗi Streak",
                    value = "${state.currentStreak} ngày",
                    subtitle = "Kỷ lục ${state.longestStreak} ngày • ❄️ ${state.freezeCount} Freeze",
                    icon = Icons.Default.LocalFireDepartment,
                    iconTint = StreakCoral,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
                SummaryKpiTile(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    title = "Đã thành thạo",
                    value = "${state.masteredCount} từ",
                    subtitle = "Tổng ${state.totalSavedCount} từ trong Sổ tay",
                    icon = Icons.Default.MilitaryTech,
                    iconTint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            }

            // Row 2 KPI: XP & Active Days + Top Strength
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryKpiTile(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    title = "Điểm XP (${if (state.period == SummaryPeriod.WEEK) "7 ngày" else "30 ngày"})",
                    value = "${state.totalXpInPeriod} XP",
                    subtitle = "${state.activeDaysInPeriod} ngày học • ${state.goalsCompletedInPeriod} ngày đạt mục tiêu",
                    icon = Icons.Default.Bolt,
                    iconTint = StreakAmber,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
                SummaryKpiTile(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    title = "Điểm mạnh nhất",
                    value = state.topStrength.skillNameVi,
                    subtitle = state.topStrength.detailVi,
                    icon = Icons.Default.EmojiEvents,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Weekly 7-day strip card
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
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
                        Text(
                            text = "Lịch tuần này",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.AcUnit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${state.freezeCount} Streak Freeze",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        state.weekStrip.forEach { day ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val bg = when {
                                    day.isCompleted -> Brush.linearGradient(listOf(StreakAmber, StreakCoral))
                                    day.isToday -> Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                        )
                                    )
                                    else -> Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day.isCompleted) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = day.date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (day.isFuture) {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                                Text(
                                    text = day.labelVi,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (day.isToday) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Bar Chart Card (Words & Practice Minutes)
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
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
                        Column {
                            Text(
                                text = "Biểu đồ theo ngày",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.totalWordsInPeriod} từ • ${state.totalMinutesInPeriod} phút luyện",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryChartMetric.entries.forEach { metric ->
                            FilterChip(
                                selected = state.metric == metric,
                                onClick = {
                                    haptics.lightTap()
                                    viewModel.selectMetric(metric)
                                },
                                label = { Text(metric.labelVi) }
                            )
                        }
                    }

                    DailyActivityBarChart(
                        bars = state.chartBars,
                        metric = state.metric
                    )
                }
            }

            // Achievements & Milestones Gallery + Shareable Progress Card
            AchievementsGallerySection(
                badges = state.badges,
                selectedFilter = state.badgeFilter,
                unlockedCount = state.unlockedBadgesCount,
                onSelectFilter = { filter ->
                    haptics.lightTap()
                    viewModel.selectBadgeFilter(filter)
                },
                onOpenShareCard = {
                    haptics.lightTap()
                    showShareDialog = true
                },
                onInspectUnlockedBadge = { badge ->
                    haptics.lightTap()
                    inspectedBadge = badge
                }
            )

            // Notable vocabulary studied this week
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Từ vựng tiêu biểu tuần này",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (state.weeklyHighlightWords.isEmpty()) {
                        Text(
                            text = "Tuần này chưa có từ nào được lưu hoặc ôn lại. Hãy tra từ hoặc mở Sổ tay Flashcard để bắt đầu!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.weeklyHighlightWords.forEach { item ->
                            WeeklyHighlightWordRow(
                                item = item,
                                onSpeak = {
                                    haptics.lightTap()
                                    viewModel.speakWord(item.entry.word)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SummaryKpiTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    BentoCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        containerColor = containerColor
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
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyActivityBarChart(
    bars: List<DailyChartBarUi>,
    metric: SummaryChartMetric
) {
    if (bars.isEmpty()) return

    val values = bars.map { bar ->
        if (metric == SummaryChartMetric.WORDS) bar.wordsCount else bar.practiceMinutes
    }
    val maxValue = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val isMonthMode = bars.size > 7

    val chartModifier = if (isMonthMode) {
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxWidth()
    }

    Row(
        modifier = chartModifier
            .height(170.dp)
            .padding(top = 6.dp),
        horizontalArrangement = if (isMonthMode) Arrangement.spacedBy(8.dp) else Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEachIndexed { idx, bar ->
            val value = values[idx]
            val ratio = (value.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
            val barColor = when {
                value == 0 -> MaterialTheme.colorScheme.surfaceVariant
                bar.isToday -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
            }

            Column(
                modifier = if (isMonthMode) Modifier.width(26.dp) else Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                if (value > 0) {
                    Text(
                        text = value.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (bar.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = " ",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .height(104.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val barHeight = if (value == 0) 6.dp else (14.dp + (90.dp * ratio))
                    Box(
                        modifier = Modifier
                            .width(if (isMonthMode) 16.dp else 22.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(barColor)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isMonthMode && idx % 5 != 0 && !bar.isToday) "" else bar.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Normal,
                    color = if (bar.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun WeeklyHighlightWordRow(
    item: SavedWordWithEntry,
    onSpeak: () -> Unit
) {
    val isMastered = item.savedWord.repetitions >= 3 && item.savedWord.intervalDays >= 7
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.entry.word,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    PosPill(item.entry.pos)
                    val semantic = EnziiTheme.semanticColors
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isMastered) semantic.successContainer else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isMastered) "Thành thạo" else "Đang ôn",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMastered) semantic.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                if (item.entry.ipaUs.isNotBlank()) {
                    Text(
                        text = item.entry.ipaUs,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = item.entry.meaningVi,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onSpeak) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Phát âm")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AchievementsGallerySection(
    badges: List<AchievementBadgeUi>,
    selectedFilter: BadgeFilter,
    unlockedCount: Int,
    onSelectFilter: (BadgeFilter) -> Unit,
    onOpenShareCard: () -> Unit,
    onInspectUnlockedBadge: (AchievementBadgeUi) -> Unit
) {
    val visibleBadges = remember(badges, selectedFilter) {
        when (selectedFilter) {
            BadgeFilter.ALL -> badges
            BadgeFilter.UNLOCKED -> badges.filter { it.isUnlocked }
            BadgeFilter.LOCKED -> badges.filter { !it.isUnlocked }
        }
    }

    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 22.dp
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Huy hiệu & Thành tựu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Đã mở khóa $unlockedCount/${badges.size} mốc thành tích",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(onClick = onOpenShareCard) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chia sẻ thẻ")
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BadgeFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(filter.labelVi) }
                    )
                }
            }

            if (visibleBadges.isEmpty()) {
                Text(
                    text = if (selectedFilter == BadgeFilter.UNLOCKED) {
                        "Bạn chưa mở khóa huy hiệu nào. Hãy giữ chuỗi Streak, học từ vựng hoặc bật Focus để nhận huy hiệu đầu tiên!"
                    } else {
                        "Chúc mừng! Bạn đã chinh phục toàn bộ huy hiệu hiện có!"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visibleBadges.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { badge ->
                                AchievementBadgeTile(
                                    badge = badge,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        if (badge.isUnlocked) {
                                            onInspectUnlockedBadge(badge)
                                        }
                                    }
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeTile(
    badge: AchievementBadgeUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tealAccent = Color(0xFF0D9488)
    val amberAccent = Color(0xFFF59E0B)
    val categoryIcon = when (badge.definition.category) {
        AchievementCategory.STREAK -> Icons.Default.LocalFireDepartment
        AchievementCategory.VOCAB -> Icons.AutoMirrored.Filled.MenuBook
        AchievementCategory.MASTERY -> Icons.Default.School
        AchievementCategory.FOCUS -> Icons.Default.Lock
    }
    val containerColor = if (badge.isUnlocked) {
        tealAccent.copy(alpha = 0.11f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
    }
    val borderStroke = if (badge.isUnlocked) {
        BorderStroke(1.2.dp, amberAccent.copy(alpha = 0.7f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))
    }

    Surface(
        onClick = onClick,
        enabled = badge.isUnlocked,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (badge.isUnlocked) amberAccent else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = if (badge.isUnlocked) Color(0xFF134E4A) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (badge.isUnlocked) tealAccent else MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = if (badge.isUnlocked) "Đã đạt" else "${badge.currentProgress}/${badge.definition.targetValue}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (badge.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = badge.definition.titleVi,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (badge.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = badge.definition.descriptionVi,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (badge.isUnlocked) {
                Text(
                    text = "Đạt ngày ${badge.unlockedDate ?: "--"} • Chạm để chia sẻ",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = tealAccent
                )
            } else {
                LinearProgressIndicator(
                    progress = { badge.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = tealAccent,
                    trackColor = MaterialTheme.colorScheme.surface
                )
            }
        }
    }
}
