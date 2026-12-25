package com.enziidict.app.feature.reading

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.ui.components.BentoCard
import com.enziidict.app.ui.components.CefrPill
import com.enziidict.app.ui.theme.CefrAdvancedFg
import com.enziidict.app.ui.theme.CefrBeginnerFg
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrIntermediateFg
import com.enziidict.app.ui.theme.CefrToeicFg
import com.enziidict.app.ui.theme.EnziiTheme

@Composable
internal fun ReadingLevelGridView(
    state: ReadingUiState,
    onOpenLevel: (VocabPackLevel) -> Unit,
    onOpenCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val byLevel = state.articlesByLevel
    Column(modifier = modifier) {
        if (state.customCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = onOpenCustom,
                    leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Bài tự tạo (${state.customCount})") }
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(VocabPackLevel.entries, key = { it.code }) { level ->
                val list = byLevel[level].orEmpty()
                val doneCount = list.count { it.readProgress >= 1f }
                ReadingLevelGridTile(
                    level = level,
                    doneCount = doneCount,
                    totalCount = list.size,
                    onClick = { onOpenLevel(level) }
                )
            }
        }
    }
}

@Composable
private fun ReadingLevelGridTile(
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
internal fun ReadingArticleListView(
    articles: List<BilingualArticleUi>,
    onOpenArticle: (Long) -> Unit,
    onDeleteCustomArticle: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (articles.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Chưa có bài đọc ở mục này",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    val semantic = EnziiTheme.semanticColors
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(articles, key = { it.id }) { article ->
            BentoCard(
                onClick = { onOpenArticle(article.id) },
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            CefrPill(article.cefrLevel)
                            Text(
                                text = article.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (article.readProgress >= 1f) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Đã đọc",
                                    tint = semantic.onSuccessContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (article.isCustom) {
                                IconButton(
                                    onClick = { onDeleteCustomArticle(article.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Xóa bài",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = article.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = article.titleVi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { article.readProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CreateReadingArticleDialog(
    isCreating: Boolean,
    errorVi: String?,
    hasApiKey: Boolean,
    onDismiss: () -> Unit,
    onCreateFromPaste: (String, VocabPackLevel, String) -> Unit,
    onCreateWithAi: (String, VocabPackLevel) -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(0) }
    var selectedLevel by remember { mutableStateOf(VocabPackLevel.B1) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var topicInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isCreating) onDismiss() },
        title = { Text("Tạo bài đọc song ngữ", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Dán văn bản", "Tạo bằng AI").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = modeIndex == idx,
                            onClick = { modeIndex = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            enabled = !isCreating
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VocabPackLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text(lvl.code, style = MaterialTheme.typography.labelSmall) },
                            enabled = !isCreating
                        )
                    }
                }

                if (modeIndex == 0) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Tiêu đề (tùy chọn)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )
                    OutlinedTextField(
                        value = bodyInput,
                        onValueChange = { bodyInput = it },
                        label = { Text("Nội dung tiếng Anh") },
                        placeholder = { Text("Dán đoạn báo hoặc truyện tiếng Anh...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp),
                        enabled = !isCreating
                    )
                } else {
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("Chủ đề muốn đọc") },
                        placeholder = { Text("VD: Space travel, Street food...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isCreating
                    )
                    if (!hasApiKey) {
                        Text(
                            text = "Cần Gemini API Key trong Cài đặt để tạo bài bằng AI.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!errorVi.isNullOrBlank()) {
                    Text(
                        text = errorVi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (modeIndex == 0) {
                        onCreateFromPaste(titleInput, selectedLevel, bodyInput)
                    } else {
                        onCreateWithAi(topicInput, selectedLevel)
                    }
                },
                enabled = !isCreating && (if (modeIndex == 0) bodyInput.isNotBlank() else topicInput.isNotBlank())
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Đang tạo...")
                } else {
                    if (modeIndex == 1) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text("Tạo bài")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isCreating) {
                Text("Đóng")
            }
        }
    )
}
