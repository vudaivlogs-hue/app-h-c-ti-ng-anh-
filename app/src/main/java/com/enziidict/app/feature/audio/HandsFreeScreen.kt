package com.enziidict.app.feature.audio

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.rememberEnziiHaptics

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HandsFreeScreen(
    onBack: () -> Unit,
    viewModel: HandsFreeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = rememberEnziiHaptics()
    val playback = state.playback
    val current = playback.currentItem

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Nghe rảnh tay", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (playback.isPlaying) {
                        IconButton(onClick = { viewModel.stop(context) }) {
                            Icon(Icons.Default.Stop, contentDescription = "Dừng phát")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Source selector
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HandsFreeSource.entries, key = { it.name }) { source ->
                        FilterChip(
                            selected = state.selectedSource == source,
                            onClick = {
                                haptics.lightTap()
                                viewModel.selectSource(source)
                            },
                            label = { Text(source.labelVi) }
                        )
                    }
                }
            }

            if (state.selectedSource == HandsFreeSource.VOCAB_LEVEL) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VocabPackLevel.entries, key = { it.code }) { level ->
                            FilterChip(
                                selected = state.selectedLevel == level,
                                onClick = {
                                    haptics.lightTap()
                                    viewModel.selectVocabLevel(level)
                                },
                                label = { Text(level.code) }
                            )
                        }
                    }
                }
            }

            // Now Playing card
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = playback.currentStep.labelVi,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (state.isLoadingQueue) {
                            Box(modifier = Modifier.height(72.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        } else if (current != null) {
                            Text(
                                text = current.titleEn,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            if (current.subtitleIpa.isNotBlank()) {
                                Text(
                                    text = current.subtitleIpa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (current.meaningVi.isNotBlank()) {
                                Text(
                                    text = current.meaningVi,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                text = "${playback.currentIndex + 1} / ${playback.queue.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = playback.statusNote ?: "Chưa có mục để phát",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = { viewModel.skipPrevious(context) },
                                enabled = playback.queue.isNotEmpty(),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.SkipPrevious, contentDescription = "Trước")
                            }
                            FilledIconButton(
                                onClick = {
                                    haptics.confirm()
                                    viewModel.togglePlayPause(context)
                                },
                                enabled = playback.queue.isNotEmpty(),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Icon(
                                    imageVector = if (playback.isPlaying && !playback.isPaused) {
                                        Icons.Default.Pause
                                    } else {
                                        Icons.Default.PlayArrow
                                    },
                                    contentDescription = "Phát / Tạm dừng",
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { viewModel.skipNext(context) },
                                enabled = playback.queue.isNotEmpty(),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Sau")
                            }
                        }
                    }
                }
            }

            // Playback controls card
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Tốc độ đọc", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.75f to "0.75x", 0.9f to "0.9x", 1.0f to "1.0x").forEach { (rate, label) ->
                                FilterChip(
                                    selected = playback.config.speechRate == rate,
                                    onClick = { viewModel.updateSpeechRate(rate) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Text("Nghỉ giữa các từ", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1.5f to "1.5s", 2.5f to "2.5s", 4.0f to "4s").forEach { (sec, label) ->
                                FilterChip(
                                    selected = playback.config.pauseSeconds == sec,
                                    onClick = { viewModel.updatePauseSeconds(sec) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Text("Hẹn giờ tắt", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "Tắt", 10 to "10p", 20 to "20p", 30 to "30p").forEach { (min, label) ->
                                FilterChip(
                                    selected = playback.config.sleepTimerMinutes == min,
                                    onClick = { viewModel.updateSleepTimer(min) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        SwitchSettingRow("Đọc nghĩa tiếng Việt", playback.config.speakVietnamese) {
                            viewModel.toggleSpeakVietnamese()
                        }
                        SwitchSettingRow("Đọc câu ví dụ", playback.config.speakExample) {
                            viewModel.toggleSpeakExample()
                        }
                        SwitchSettingRow("Lặp danh sách", playback.config.loopPlaylist) {
                            viewModel.toggleLoop()
                        }
                    }
                }
            }

            // Upcoming queue
            if (playback.queue.isNotEmpty()) {
                item {
                    Text(
                        text = "Danh sách (${playback.queue.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                itemsIndexed(playback.queue, key = { _, it -> it.id }) { idx, item ->
                    val isActive = idx == playback.currentIndex
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.jumpToIndex(context, idx) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.titleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.meaningVi.isNotBlank()) {
                                    Text(
                                        text = item.meaningVi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SwitchSettingRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
