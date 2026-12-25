package com.enziidict.app.feature.shadowing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.audio.DetailedPronunciationResult
import com.enziidict.app.core.audio.EndingSoundIssue
import com.enziidict.app.core.audio.WordMatchStatus
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.core.network.ShadowingAiFeedback
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.CefrPill
import com.enziidict.app.ui.components.StructuredSpeakingFeedbackCard
import com.enziidict.app.ui.theme.CefrAdvancedFg
import com.enziidict.app.ui.theme.CefrBeginnerFg
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrIntermediateFg
import com.enziidict.app.ui.theme.CefrToeicFg
import com.enziidict.app.ui.theme.EnziiTheme
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PracticeProgressCard(
    log: ShadowingPracticeLog,
    onTapTrickyWord: (String) -> Unit
) {
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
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
                        Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tiến bộ câu này (${log.attemptsCount} lần thử)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Gần nhất: ${log.lastScore} • Cao nhất: ${log.bestScore}/100",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (log.trickyWords.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Từ hay vấp:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    log.trickyWords.forEach { w ->
                        AssistChip(
                            onClick = { onTapTrickyWord(w) },
                            label = { Text(w) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun WordDiffHighlightSection(
    result: DetailedPronunciationResult,
    recognizedTranscript: String,
    onTapWord: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Đối chiếu từng từ (chạm để nghe)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Khớp ${result.scorePercent}%",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        val semantic = EnziiTheme.semanticColors
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("● Đúng", style = MaterialTheme.typography.labelSmall, color = semantic.onSuccessContainer)
            Text("● Đọc lệch", style = MaterialTheme.typography.labelSmall, color = semantic.onWarningContainer)
            Text("● Bỏ sót", style = MaterialTheme.typography.labelSmall, color = semantic.onErrorSoftContainer)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            result.wordMatches.forEach { match ->
                val (bg, fg, deco) = when (match.status) {
                    WordMatchStatus.CORRECT -> Triple(
                        semantic.successContainer,
                        semantic.onSuccessContainer,
                        TextDecoration.None
                    )
                    WordMatchStatus.MISPRONOUNCED -> Triple(
                        semantic.warningContainer,
                        semantic.onWarningContainer,
                        TextDecoration.Underline
                    )
                    WordMatchStatus.MISSED -> Triple(
                        semantic.errorSoftContainer,
                        semantic.onErrorSoftContainer,
                        TextDecoration.LineThrough
                    )
                }

                Surface(
                    onClick = { onTapWord(match.normalizedWord) },
                    shape = RoundedCornerShape(10.dp),
                    color = bg
                ) {
                    Text(
                        text = match.displayWord,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                        textDecoration = deco
                    )
                }
            }
        }

        if (recognizedTranscript.isNotBlank()) {
            Text(
                text = "Nhận diện được: \"$recognizedTranscript\"",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EndingSoundCoachSection(
    issues: List<EndingSoundIssue>,
    onTapWord: (String) -> Unit
) {
    if (issues.isEmpty()) return
    val semantic = EnziiTheme.semanticColors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = semantic.warningContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Âm cuối cần bật rõ (${issues.size})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = semantic.onWarningContainer
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                issues.forEach { issue ->
                    AssistChip(
                        onClick = { onTapWord(issue.expectedWord) },
                        label = {
                            Text(
                                text = "${issue.expectedWord} (${issue.targetEnding})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            }
            issues.take(2).forEach { issue ->
                Text(
                    text = "• ${issue.tipVi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.onWarningContainer
                )
            }
        }
    }
}

@Composable
internal fun ShadowingLevelGridView(
    itemsByLevel: Map<VocabPackLevel, List<ShadowingItem>>,
    onOpenLevel: (VocabPackLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        gridItems(VocabPackLevel.entries, key = { it.code }) { level ->
            val count = itemsByLevel[level]?.size ?: 0
            val accent = when (level) {
                VocabPackLevel.IELTS -> CefrIeltsFg
                VocabPackLevel.TOEIC -> CefrToeicFg
                VocabPackLevel.C1, VocabPackLevel.C2 -> CefrAdvancedFg
                VocabPackLevel.B1, VocabPackLevel.B2 -> CefrIntermediateFg
                VocabPackLevel.A1, VocabPackLevel.A2 -> CefrBeginnerFg
            }
            Surface(
                onClick = { onOpenLevel(level) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 104.dp),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CefrPill(level = level.code)
                        Text(
                            text = "$count câu",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = level.groupTitleVi,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun ShadowingPackListView(
    items: List<ShadowingItem>,
    onSelectItem: (ShadowingItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Chưa có câu luyện", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { item ->
            BentoCard(
                onClick = { onSelectItem(item) },
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.sentenceEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.meaningVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun AiPronunciationFeedbackSection(
    feedback: ShadowingAiFeedback,
    targetSentence: String,
    onPlaySample: (String) -> Unit,
    onRetrySentence: () -> Unit,
    onNextSentence: () -> Unit
) {
    val goodItems = feedback.whatWentWell.ifEmpty {
        listOfNotNull(feedback.summaryVi.takeIf { it.isNotBlank() })
    }
    val improveItems = feedback.needsImprovement.ifEmpty {
        (feedback.stressNotes + feedback.linkingAndRhythmTips).distinct()
    }
    val retryTip = feedback.naturalRetryTipVi.ifBlank {
        feedback.linkingAndRhythmTips.firstOrNull().orEmpty().ifBlank { feedback.summaryVi }
    }
    val samplePhrase = feedback.sampleRepeatPhrase.ifBlank { targetSentence }

    StructuredSpeakingFeedbackCard(
        title = "Phản hồi sửa lỗi Shadowing AI",
        score = feedback.fluencyScore,
        whatWentWell = goodItems,
        needsImprovement = improveItems,
        naturalRetryTipVi = retryTip,
        sampleRepeatPhrase = samplePhrase,
        onPlaySample = onPlaySample,
        onRetrySentence = onRetrySentence,
        onNextSentence = onNextSentence
    )
}

@Composable
internal fun RecordingWaveBar(
    amplitude: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val smooth by animateFloatAsState(
        targetValue = amplitude.coerceIn(0.08f, 1f),
        animationSpec = tween(durationMillis = 75),
        label = "shadowing_rec_wave"
    )

    Canvas(modifier = modifier) {
        val bars = 17
        val center = bars / 2
        val gap = 6.dp.toPx()
        val width = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(3f)
        val maxH = size.height

        for (i in 0 until bars) {
            val falloff = 1f - (abs(i - center).toFloat() / (center + 1).toFloat())
            val h = (maxH * (0.2f + 0.8f * falloff) * smooth).coerceIn(5.dp.toPx(), maxH)
            val left = i * (width + gap)
            val top = (maxH - h) / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, top),
                size = Size(width, h),
                cornerRadius = CornerRadius(width / 2f, width / 2f)
            )
        }
    }
}

internal fun formatRecordMillis(ms: Long): String {
    val totalSec = (ms / 1000L).toInt()
    val mins = totalSec / 60
    val secs = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
