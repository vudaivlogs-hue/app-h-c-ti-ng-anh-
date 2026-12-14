package com.enziidict.app.feature.srs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.model.ReviewGrade
import com.enziidict.app.feature.progress.FlashcardRecapCard
import com.enziidict.app.ui.components.CefrPill
import com.enziidict.app.ui.components.FlashcardIllustrationCard
import com.enziidict.app.ui.components.IpaAudioPill
import com.enziidict.app.ui.components.PosPill
import com.enziidict.app.ui.components.parseFolderColor
import com.enziidict.app.ui.theme.CefrAdvancedFg
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrIntermediateFg
import com.enziidict.app.ui.theme.CefrToeicFg
import com.enziidict.app.ui.theme.EnziiTheme

@Composable
internal fun FolderFilterCard(
    title: String,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(128.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            accentColor.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
internal fun LevelGridTile(
    group: VocabLevelGroupUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = levelAccentColor(group.level.code)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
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
            CefrPill(level = group.level.code)
            Text(
                text = group.level.groupTitleVi,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun LevelTopicsGridScreen(
    group: VocabLevelGroupUi,
    isLoading: Boolean,
    onBack: () -> Unit,
    onStudyGroup: () -> Unit,
    onStudyTopic: (Long) -> Unit
) {
    val accent = levelAccentColor(group.level.code)

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
            }
            Text(
                text = group.level.groupTitleVi,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = onStudyGroup,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = accent.copy(alpha = 0.16f),
                    contentColor = accent
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = accent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Học cả nhóm",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (isLoading && group.topics.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = accent)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(group.topics, key = { it.id }) { topic ->
                    TopicGridTile(
                        topic = topic,
                        fallbackAccent = accent,
                        onClick = { onStudyTopic(topic.id) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun TopicGridTile(
    topic: WordFolderUi,
    fallbackAccent: Color,
    onClick: () -> Unit
) {
    val iconAccent = parseFolderColor(topic.colorHex, fallbackAccent)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mapTopicIcon(topic.iconName),
                    contentDescription = null,
                    tint = iconAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = topic.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

internal fun levelAccentColor(levelCode: String): Color = when (levelCode.uppercase()) {
    "IELTS" -> CefrIeltsFg
    "TOEIC" -> CefrToeicFg
    "C1", "C2" -> CefrAdvancedFg
    "B1", "B2" -> CefrIntermediateFg
    else -> Color(0xFF0D9488)
}

internal fun mapTopicIcon(iconName: String): ImageVector = when (iconName.lowercase()) {
    "family", "groups" -> Icons.Default.Groups
    "restaurant" -> Icons.Default.Restaurant
    "schedule" -> Icons.Default.Schedule
    "home" -> Icons.Default.Home
    "wb_sunny" -> Icons.Default.WbSunny
    "flight" -> Icons.Default.Flight
    "shopping_bag" -> Icons.Default.ShoppingBag
    "favorite" -> Icons.Default.Favorite
    "school" -> Icons.Default.School
    "headphones" -> Icons.Default.Headphones
    "work" -> Icons.Default.Work
    "devices" -> Icons.Default.Devices
    "eco" -> Icons.Default.Park
    "forum" -> Icons.Default.Forum
    "trending_up" -> Icons.AutoMirrored.Filled.TrendingUp
    "article" -> Icons.AutoMirrored.Filled.Article
    "science" -> Icons.Default.Science
    "psychology" -> Icons.Default.Psychology
    "policy" -> Icons.Default.Policy
    "biotech" -> Icons.Default.Biotech
    "account_balance" -> Icons.Default.AccountBalance
    "balance" -> Icons.Default.Balance
    "record_voice_over" -> Icons.Default.RecordVoiceOver
    "auto_stories" -> Icons.Default.AutoStories
    "public" -> Icons.Default.Public
    "gavel" -> Icons.Default.Gavel
    "handshake" -> Icons.Default.Handshake
    "local_shipping" -> Icons.Default.LocalShipping
    else -> Icons.Default.Folder
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FlashcardReviewMode(
    title: String,
    card: FlashcardCardUi?,
    isFlipped: Boolean,
    reviewedCount: Int,
    sessionTotal: Int,
    sessionCompleted: Boolean,
    sessionRecap: SrsSessionRecapUi?,
    showFlashcardImages: Boolean,
    flashcardImageOnFront: Boolean,
    recallMode: FlashcardRecallMode,
    recallInput: String,
    recallSubmitted: Boolean,
    recallWasCorrect: Boolean?,
    onRecallInputChange: (String) -> Unit,
    onSubmitRecall: () -> Unit,
    onToggleShowImages: (Boolean) -> Unit,
    onToggleImageOnFront: (Boolean) -> Unit,
    onOpenLearningSummary: () -> Unit,
    onBack: () -> Unit,
    onToggleFlip: () -> Unit,
    onSpeak: (String, TtsAccent) -> Unit,
    onGrade: (ReviewGrade) -> Unit
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
        label = "flashcard_flip_3d"
    )
    var showCardSettingsMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${reviewedCount.coerceAtMost(sessionTotal)} / $sessionTotal",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0D9488),
                    fontWeight = FontWeight.Bold
                )
                Box {
                    IconButton(onClick = { showCardSettingsMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Cài đặt thẻ Flashcard"
                        )
                    }
                    DropdownMenu(
                        expanded = showCardSettingsMenu,
                        onDismissRequest = { showCardSettingsMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Hiển thị ảnh minh họa",
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                    Switch(
                                        checked = showFlashcardImages,
                                        onCheckedChange = null
                                    )
                                }
                            },
                            onClick = { onToggleShowImages(!showFlashcardImages) }
                        )
                        if (showFlashcardImages) {
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Đặt ảnh ở mặt trước",
                                            modifier = Modifier.padding(end = 12.dp)
                                        )
                                        Switch(
                                            checked = flashcardImageOnFront,
                                            onCheckedChange = null
                                        )
                                    }
                                },
                                onClick = { onToggleImageOnFront(!flashcardImageOnFront) }
                            )
                        }
                    }
                }
            }
        }

        val progress = if (sessionTotal > 0) reviewedCount.toFloat() / sessionTotal.toFloat() else 0f
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = Color(0xFF0D9488),
            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        )

        if (sessionCompleted || card == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                FlashcardRecapCard(
                    recap = sessionRecap,
                    reviewedCountFallback = reviewedCount,
                    onOpenLearningSummary = onOpenLearningSummary,
                    onBack = onBack
                )
            }
            return
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .clickable { onToggleFlip() },
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (rotation <= 90f) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                }
            )
        ) {
            if (rotation <= 90f) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                listOfNotNull(
                                    card.item.savedWord.folderName,
                                    card.displayLevel
                                ).joinToString(" • ")
                            )
                        }
                    )
                    if (showFlashcardImages && flashcardImageOnFront) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlashcardIllustrationCard(
                            imageUrl = card.resolvedImageUrl,
                            isResolving = card.isResolvingImage,
                            visualMeta = card.visualMeta,
                            fallbackWord = card.item.entry.word,
                            partOfSpeech = card.item.entry.pos,
                            levelCode = card.displayLevel,
                            topicIcon = mapTopicIcon(card.visualMeta?.iconName ?: "school"),
                            height = 128.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    if (recallMode == FlashcardRecallMode.TYPE_ENGLISH) {
                        Text(
                            text = card.item.entry.meaningVi,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PosPill(card.item.entry.pos)
                            card.displayLevel?.let { CefrPill(it) }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = { onSpeak(card.item.entry.word, TtsAccent.UK) },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Nghe UK") }
                            )
                            AssistChip(
                                onClick = { onSpeak(card.item.entry.word, TtsAccent.US) },
                                leadingIcon = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Nghe US") }
                            )
                        }
                    } else {
                        Text(
                            text = card.item.entry.word,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PosPill(card.item.entry.pos)
                            card.displayLevel?.let { CefrPill(it) }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IpaAudioPill(
                                accentLabel = "UK",
                                ipa = card.item.entry.ipaUk,
                                onClick = { onSpeak(card.item.entry.word, TtsAccent.UK) }
                            )
                            IpaAudioPill(
                                accentLabel = "US",
                                ipa = card.item.entry.ipaUs,
                                onClick = { onSpeak(card.item.entry.word, TtsAccent.US) }
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (recallSubmitted && recallInput.isNotBlank()) {
                        val semantic = EnziiTheme.semanticColors
                        val matched = recallWasCorrect == true
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (matched) semantic.successContainer else semantic.errorSoftContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bạn gõ: ${recallInput.trim()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (matched) semantic.onSuccessContainer else semantic.onErrorSoftContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (matched) "Chính xác" else "Chưa khớp",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (matched) semantic.onSuccessContainer else semantic.onErrorSoftContainer
                                )
                            }
                        }
                    }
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
                                    text = card.item.entry.word,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                card.displayLevel?.let { CefrPill(it) }
                            }
                            Text(
                                text = "${card.item.entry.pos} • ${card.item.entry.ipaUs}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onSpeak(card.item.entry.word, TtsAccent.US) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Phát âm")
                        }
                    }

                    HorizontalDivider()

                    Text(
                        text = card.item.entry.meaningVi,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (showFlashcardImages && !flashcardImageOnFront) {
                        FlashcardIllustrationCard(
                            imageUrl = card.resolvedImageUrl,
                            isResolving = card.isResolvingImage,
                            visualMeta = card.visualMeta,
                            fallbackWord = card.item.entry.word,
                            partOfSpeech = card.item.entry.pos,
                            levelCode = card.displayLevel,
                            topicIcon = mapTopicIcon(card.visualMeta?.iconName ?: "school"),
                            height = 136.dp
                        )
                    }

                    if (card.examples.isNotEmpty()) {
                        Text(
                            text = "Ví dụ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        card.examples.forEach { ex ->
                            Text("• ${ex.en}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (ex.vi.isNotBlank()) {
                                Text(
                                    "  ${ex.vi}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (card.collocations.isNotEmpty()) {
                        Text(
                            text = "Collocations",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        card.collocations.forEach { col ->
                            Text("• ${col.phrase} — ${col.meaningVi}", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (card.synonyms.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            card.synonyms.forEach { syn ->
                                SuggestionChip(onClick = {}, label = { Text(syn) })
                            }
                        }
                    }
                }
            }
        }

        if (!isFlipped) {
            val placeholderText = when (recallMode) {
                FlashcardRecallMode.TYPE_ENGLISH -> "Gõ từ tiếng Anh..."
                FlashcardRecallMode.TRANSLATE_VI -> "Gõ nghĩa tiếng Việt..."
                FlashcardRecallMode.COPY_ENGLISH -> "Chép lại từ tiếng Anh..."
            }
            OutlinedTextField(
                value = recallInput,
                onValueChange = onRecallInputChange,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholderText) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (recallInput.isNotBlank()) {
                            onSubmitRecall()
                        }
                    }
                )
            )

            Button(
                onClick = onSubmitRecall,
                enabled = recallInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (recallInput.isNotBlank()) Icons.Default.Refresh else Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mở thẻ", fontWeight = FontWeight.Bold)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReviewGrade.entries.forEach { grade ->
                    val previewText = card.intervalPreviews[grade].orEmpty()
                    val containerColor = when (grade) {
                        ReviewGrade.AGAIN -> MaterialTheme.colorScheme.errorContainer
                        ReviewGrade.HARD -> Color(0xFFFFE7C2)
                        ReviewGrade.GOOD -> MaterialTheme.colorScheme.primaryContainer
                        ReviewGrade.EASY -> Color(0xFFD5F2DC)
                    }
                    val contentColor = when (grade) {
                        ReviewGrade.AGAIN -> MaterialTheme.colorScheme.onErrorContainer
                        ReviewGrade.HARD -> Color(0xFF5D3A00)
                        ReviewGrade.GOOD -> MaterialTheme.colorScheme.onPrimaryContainer
                        ReviewGrade.EASY -> Color(0xFF0A4A23)
                    }

                    Button(
                        onClick = { onGrade(grade) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor
                        )
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = grade.labelEn,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
