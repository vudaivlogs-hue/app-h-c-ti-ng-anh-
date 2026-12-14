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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.audio.DetailedPronunciationResult
import com.enziidict.app.core.audio.DeviceTtsVoice
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.WordMatchStatus
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.CefrPill
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.theme.CefrAdvancedFg
import com.enziidict.app.ui.theme.CefrBeginnerFg
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrIntermediateFg
import com.enziidict.app.ui.theme.CefrToeicFg
import com.enziidict.app.ui.theme.EnziiTheme

@Composable
internal fun ListeningLevelGridView(
    state: ListeningUiState,
    onOpenLevel: (VocabPackLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.isLoading) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val byLevel = state.lessonsByLevel
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        gridItems(VocabPackLevel.entries, key = { it.code }) { level ->
            val levelLessons = byLevel[level].orEmpty()
            val doneCount = levelLessons.count { lesson ->
                val p = state.progressByLessonId[lesson.id]
                p?.completedComprehension == true || p?.completedDictation == true
            }
            ListeningLevelGridTile(
                level = level,
                doneCount = doneCount,
                totalCount = levelLessons.size,
                onClick = { onOpenLevel(level) }
            )
        }
    }
}

@Composable
private fun ListeningLevelGridTile(
    level: VocabPackLevel,
    doneCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val accent = when (level) {
        VocabPackLevel.IELTS -> CefrIeltsFg
        VocabPackLevel.TOEIC -> CefrToeicFg
        VocabPackLevel.C1, VocabPackLevel.C2 -> CefrAdvancedFg
        VocabPackLevel.B1, VocabPackLevel.B2 -> CefrIntermediateFg
        VocabPackLevel.A1, VocabPackLevel.A2 -> CefrBeginnerFg
    }

    Surface(
        onClick = onClick,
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
                    text = if (doneCount > 0) "$doneCount/$totalCount bài" else "$totalCount bài",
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

@Composable
internal fun ListeningCatalogView(
    lessons: List<ListeningLesson>,
    progressByLessonId: Map<String, ListeningProgressEntity>,
    isLoading: Boolean,
    onOpenLesson: (ListeningLesson) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLoading) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(lessons, key = { it.id }) { lesson ->
            val progress = progressByLessonId[lesson.id]
            ListeningLessonCard(
                lesson = lesson,
                progress = progress,
                onClick = { onOpenLesson(lesson) }
            )
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
internal fun ListeningLessonCard(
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
                        tint = EnziiTheme.semanticColors.onSuccessContainer,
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
internal fun ProgressScorePill(label: String) {
    val semantic = EnziiTheme.semanticColors
    Surface(
        shape = RoundedCornerShape(50),
        color = semantic.successContainer
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = semantic.onSuccessContainer
        )
    }
}

@Composable
internal fun ListeningAudioPlayerCard(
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
                    val isDictationTyping = state.activeMode == ListeningMode.DICTATION && !state.isPlaying
                    DuiMascotView(
                        state = MascotState(
                            mood = if (state.isPlaying) MascotMood.FOCUSED else MascotMood.INQUISITIVE,
                            motionLevel = if (isDictationTyping) MascotMotionLevel.SUBTLE else MascotMotionLevel.STANDARD,
                            action = if (state.isPlaying) MascotAction.LISTEN_GROOVE else MascotAction.STUDY_START,
                            actionTriggerKey = if (state.isPlaying) 2 else 1
                        ),
                        size = 46.dp
                    )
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
internal fun ComprehensionPanel(
    lesson: ListeningLesson,
    state: ListeningUiState,
    onSelectOption: (String, Int) -> Unit,
    onSubmit: () -> Unit,
    onReset: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        state.comprehensionScorePercent?.let { score ->
            val semantic = EnziiTheme.semanticColors
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                containerColor = if (score >= 70) semantic.successContainer else MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DuiMascotView(
                        state = MascotState(
                            mood = if (score >= 70) MascotMood.HAPPY else MascotMood.INQUISITIVE,
                            motionLevel = if (score >= 70) MascotMotionLevel.EXPRESSIVE else MascotMotionLevel.STANDARD,
                            action = if (score >= 70) MascotAction.CELEBRATE_JUMP else MascotAction.WRONG_OOPS,
                            actionTriggerKey = score
                        ),
                        size = 54.dp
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
                                "Bật Transcript ở dưới để kiểm tra từ khóa bạn bỏ lỡ nhé!"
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
                            state.comprehensionSubmitted && isCorrectOpt -> EnziiTheme.semanticColors.successContainer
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
internal fun DictationPanel(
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
                label = { Text("Gõ lại câu bạn nghe được") },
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val dictationPassed = result.scorePercent >= 80
                    DuiMascotView(
                        state = MascotState(
                            mood = if (dictationPassed) MascotMood.HAPPY else MascotMood.INQUISITIVE,
                            motionLevel = if (dictationPassed) MascotMotionLevel.EXPRESSIVE else MascotMotionLevel.STANDARD,
                            action = if (dictationPassed) MascotAction.CELEBRATE_JUMP else MascotAction.WRONG_OOPS,
                            actionTriggerKey = result.scorePercent
                        ),
                        size = 48.dp
                    )
                    Text(
                        text = "Đối chiếu từng từ (${result.scorePercent}%):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                val semantic = EnziiTheme.semanticColors
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.wordMatches.forEach { item ->
                        val (chipBg, chipFg) = when (item.status) {
                            WordMatchStatus.CORRECT -> semantic.successContainer to semantic.onSuccessContainer
                            WordMatchStatus.MISPRONOUNCED -> semantic.warningContainer to semantic.onWarningContainer
                            WordMatchStatus.MISSED -> semantic.errorSoftContainer to semantic.onErrorSoftContainer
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
                    text = "Xanh: đúng • Vàng: lệch • Đỏ: thiếu",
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

@Composable
internal fun TtsVoicePickerDialog(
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
