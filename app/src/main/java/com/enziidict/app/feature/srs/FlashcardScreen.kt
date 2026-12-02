package com.enziidict.app.feature.srs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalShipping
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.model.ReviewGrade
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.feature.progress.FlashcardRecapCard
import com.enziidict.app.ui.components.CefrPill
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.FOLDER_COLOR_PALETTE
import com.enziidict.app.ui.components.FlashcardIllustrationCard
import com.enziidict.app.ui.components.IpaAudioPill
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.PosPill
import com.enziidict.app.ui.components.mascotStateForVocabFilter
import com.enziidict.app.ui.components.parseFolderColor
import com.enziidict.app.ui.components.rememberEnziiHaptics
import com.enziidict.app.ui.theme.CefrAdvancedFg
import com.enziidict.app.ui.theme.CefrIeltsFg
import com.enziidict.app.ui.theme.CefrIntermediateFg
import com.enziidict.app.ui.theme.CefrToeicFg
import java.util.Locale

@Composable
fun FlashcardScreen(
    autoStartDueReview: Boolean = false,
    onAutoStartDueReviewConsumed: () -> Unit = {},
    onOpenLearningSummary: () -> Unit = {},
    viewModel: SrsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<WordFolderUi?>(null) }

    LaunchedEffect(autoStartDueReview) {
        if (autoStartDueReview) {
            onAutoStartDueReviewConsumed()
            viewModel.startReviewSession(null)
        }
    }

    if (state.activeReviewTitle != null) {
        FlashcardReviewMode(
            title = state.activeReviewTitle.orEmpty(),
            card = state.currentCard,
            isFlipped = state.isFlipped,
            reviewedCount = state.reviewedCount,
            sessionTotal = state.sessionTotal,
            sessionCompleted = state.sessionCompleted,
            sessionRecap = state.sessionRecap,
            showFlashcardImages = state.showFlashcardImages,
            flashcardImageOnFront = state.flashcardImageOnFront,
            onToggleShowImages = { enabled ->
                haptics.lightTap()
                viewModel.toggleShowFlashcardImages(enabled)
            },
            onToggleImageOnFront = { onFront ->
                haptics.lightTap()
                viewModel.toggleFlashcardImageOnFront(onFront)
            },
            onOpenLearningSummary = {
                viewModel.exitReviewSession()
                onOpenLearningSummary()
            },
            onBack = viewModel::exitReviewSession,
            onToggleFlip = {
                haptics.lightTap()
                viewModel.toggleFlip()
            },
            onSpeak = { w, a ->
                haptics.lightTap()
                viewModel.speakWord(w, a)
            },
            onGrade = { grade ->
                haptics.confirm()
                viewModel.gradeCurrentCard(grade)
            }
        )
    } else {
        FlashcardHubScreen(
            state = state,
            onSelectPersonalFolder = { id ->
                haptics.lightTap()
                viewModel.selectFolderFilter(id)
            },
            onStartPersonalReview = { folderId ->
                haptics.confirm()
                viewModel.startReviewSession(folderId)
            },
            onOpenCreateFolder = { showCreateFolderDialog = true },
            onRequestRenameFolder = { renamingFolder = it },
            onDeleteCustomFolder = { folder ->
                viewModel.deleteCustomFolder(folder.id, folder.name)
            },
            onToggleExpandLevel = { levelCode ->
                haptics.lightTap()
                viewModel.toggleExpandLevelGroup(levelCode)
            },
            onStudyLevelGroup = { level ->
                haptics.confirm()
                viewModel.startLevelGroupStudy(level)
            },
            onStudyTopic = { folderId ->
                haptics.confirm()
                viewModel.startBuiltInTopicStudy(folderId)
            }
        )
    }

    if (showCreateFolderDialog) {
        var folderInput by remember { mutableStateOf("") }
        var selectedColorHex by remember { mutableStateOf(FOLDER_COLOR_PALETTE[1]) }
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text("Tạo thư mục từ vựng") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = folderInput,
                        onValueChange = { folderInput = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("VD: Động vật, IELTS Writing, Giao tiếp...") }
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Màu:", style = MaterialTheme.typography.labelMedium)
                        FOLDER_COLOR_PALETTE.forEach { hex ->
                            val swatch = parseFolderColor(hex, MaterialTheme.colorScheme.primary)
                            val isSelected = hex == selectedColorHex
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedColorHex = hex }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.createCustomFolder(folderInput, selectedColorHex)
                        showCreateFolderDialog = false
                    },
                    enabled = folderInput.isNotBlank()
                ) {
                    Text("Tạo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    renamingFolder?.let { folder ->
        var renameInput by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { renamingFolder = null },
            title = { Text("Đổi tên thư mục") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.renameCustomFolder(folder.id, renameInput)
                        renamingFolder = null
                    },
                    enabled = renameInput.isNotBlank() && renameInput.trim() != folder.name
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingFolder = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun FlashcardHubScreen(
    state: SrsUiState,
    onSelectPersonalFolder: (Long?) -> Unit,
    onStartPersonalReview: (Long?) -> Unit,
    onOpenCreateFolder: () -> Unit,
    onRequestRenameFolder: (WordFolderUi) -> Unit,
    onDeleteCustomFolder: (WordFolderUi) -> Unit,
    onToggleExpandLevel: (String) -> Unit,
    onStudyLevelGroup: (VocabPackLevel) -> Unit,
    onStudyTopic: (Long) -> Unit
) {
    val mascotState = mascotStateForVocabFilter(state.expandedLevelCode)
    val selectedFolder = state.personalFolders.firstOrNull { it.id == state.selectedFolderId }
    val activeTitle = selectedFolder?.name ?: "Tất cả thư mục của tôi"
    val activeTotalCount = selectedFolder?.totalCount ?: state.personalTotalCards
    val activeDueCount = selectedFolder?.dueCount ?: state.personalDueCount
    val canStudyPersonal = if (selectedFolder != null) activeTotalCount > 0 else state.dueCount > 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Compact Top Summary & Mascot Header
        item(key = "hub_header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DuiMascotView(
                        state = mascotState.copy(motionLevel = MascotMotionLevel.SUBTLE),
                        size = 50.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Sổ tay & Flashcard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Đến hạn: ${state.dueCount} • Từ của tôi: ${state.personalTotalCards}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    if (state.dueCount > 0) {
                        Button(
                            onClick = { onStartPersonalReview(null) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Ôn nhanh",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        state.statusMessage?.let { msg ->
            item(key = "status_msg") {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // 2. Section: "Thư mục của tôi" (gọn gàng, không liệt kê danh sách từ bên dưới)
        item(key = "personal_folders_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thư mục của tôi (${state.personalFolders.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(
                    onClick = onOpenCreateFolder,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Thư mục mới")
                }
            }
        }

        item(key = "personal_folders_strip") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item(key = "folder_all") {
                    FolderFilterCard(
                        title = "Tất cả",
                        wordCount = state.personalTotalCards,
                        dueCount = state.personalDueCount,
                        accentColor = MaterialTheme.colorScheme.primary,
                        selected = state.selectedFolderId == null,
                        onClick = { onSelectPersonalFolder(null) }
                    )
                }
                items(state.personalFolders, key = { it.id }) { folder ->
                    FolderFilterCard(
                        title = folder.name,
                        wordCount = folder.totalCount,
                        dueCount = folder.dueCount,
                        accentColor = parseFolderColor(folder.colorHex, MaterialTheme.colorScheme.primary),
                        selected = state.selectedFolderId == folder.id,
                        onClick = { onSelectPersonalFolder(folder.id) }
                    )
                }
            }
        }

        item(key = "personal_folder_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$activeTotalCount từ • $activeDueCount đến hạn",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedFolder != null && !selectedFolder.isDefault && !selectedFolder.isBuiltIn) {
                        IconButton(onClick = { onRequestRenameFolder(selectedFolder) }) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Đổi tên thư mục",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteCustomFolder(selectedFolder) }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Xóa thư mục",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = { onStartPersonalReview(state.selectedFolderId) },
                        enabled = canStudyPersonal,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (activeDueCount > 0) "Ôn ($activeDueCount)" else "Học")
                    }
                }
            }
        }

        // 3. Section: Expandable Level / Exam Group Cards (A1, A2, B1, B2, C1, C2, IELTS, TOEIC)
        item(key = "builtin_groups_header") {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kho chủ đề theo Cấp độ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.builtInMasteredCards}/${state.builtInTotalCards} đã thuộc",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(state.levelGroups, key = { "group_${it.level.code}" }) { group ->
            val isExpanded = state.expandedLevelCode == group.level.code
            val isLoading = state.loadingLevelCode == group.level.code

            LevelGroupCard(
                group = group,
                isExpanded = isExpanded,
                isLoading = isLoading,
                onToggleExpand = { onToggleExpandLevel(group.level.code) },
                onStudyGroup = { onStudyLevelGroup(group.level) },
                onStudyTopic = onStudyTopic
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FolderFilterCard(
    title: String,
    wordCount: Int,
    dueCount: Int,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(136.dp)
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
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
                if (dueCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor
                    ) {
                        Text(
                            text = "$dueCount ôn",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$wordCount từ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LevelGroupCard(
    group: VocabLevelGroupUi,
    isExpanded: Boolean,
    isLoading: Boolean,
    onToggleExpand: () -> Unit,
    onStudyGroup: () -> Unit,
    onStudyTopic: (Long) -> Unit
) {
    val accent = levelAccentColor(group.level.code)
    val progress = if (group.totalCount > 0) {
        (group.masteredCount.toFloat() / group.totalCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "group_expand_arrow"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
        ),
        shadowElevation = if (isExpanded) 2.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Group Header Row (tap anywhere to expand/collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CefrPill(level = group.level.code)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = group.level.groupTitleVi,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLoading && group.topics.isEmpty()) {
                            "Đang nạp ${group.displayTopicCount} chủ đề..."
                        } else {
                            "${group.displayTopicCount} chủ đề • ${group.masteredCount}/${group.totalCount} đã thuộc"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                    )
                }

                FilledTonalButton(
                    onClick = onStudyGroup,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = accent.copy(alpha = 0.15f),
                        contentColor = accent
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = accent
                        )
                    } else {
                        Text(
                            text = "Học cả nhóm",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Thu gọn" else "Mở rộng",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(arrowRotation)
                )
            }

            // Expanded Sub-Topics List
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = tween(220)) + fadeIn(animationSpec = tween(180)),
                exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))
                    if (group.topics.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = accent
                            )
                            Text(
                                text = "Đang nạp danh sách chủ đề ${group.level.code}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        group.topics.forEachIndexed { index, topic ->
                            TopicSubRow(
                                topic = topic,
                                fallbackAccent = accent,
                                onClick = { onStudyTopic(topic.id) }
                            )
                            if (index < group.topics.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicSubRow(
    topic: WordFolderUi,
    fallbackAccent: Color,
    onClick: () -> Unit
) {
    val iconAccent = parseFolderColor(topic.colorHex, fallbackAccent)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconAccent.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = mapTopicIcon(topic.iconName),
                contentDescription = null,
                tint = iconAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Text(
            text = topic.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${topic.masteredCount}/${topic.totalCount}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Học chủ đề",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun levelAccentColor(levelCode: String): Color = when (levelCode.uppercase()) {
    "IELTS" -> CefrIeltsFg
    "TOEIC" -> CefrToeicFg
    "C1", "C2" -> CefrAdvancedFg
    "B1", "B2" -> CefrIntermediateFg
    else -> Color(0xFF0D9488)
}

private fun mapTopicIcon(iconName: String): ImageVector = when (iconName.lowercase()) {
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
private fun FlashcardReviewMode(
    title: String,
    card: FlashcardCardUi?,
    isFlipped: Boolean,
    reviewedCount: Int,
    sessionTotal: Int,
    sessionCompleted: Boolean,
    sessionRecap: SrsSessionRecapUi?,
    showFlashcardImages: Boolean,
    flashcardImageOnFront: Boolean,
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                            onClick = {
                                onToggleShowImages(!showFlashcardImages)
                            }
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
                                onClick = {
                                    onToggleImageOnFront(!flashcardImageOnFront)
                                }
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

        // 3D Flipping Flashcard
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
                // Front face
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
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
                        Spacer(modifier = Modifier.height(12.dp))
                        FlashcardIllustrationCard(
                            imageUrl = card.resolvedImageUrl,
                            isResolving = card.isResolvingImage,
                            visualMeta = card.visualMeta,
                            fallbackWord = card.item.entry.word,
                            partOfSpeech = card.item.entry.pos,
                            levelCode = card.displayLevel,
                            topicIcon = mapTopicIcon(card.visualMeta?.iconName ?: "school"),
                            height = 142.dp
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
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
                    Spacer(modifier = Modifier.height(14.dp))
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
                    Spacer(modifier = Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chạm vào thẻ để lật xem nghĩa",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Back face (counter-rotated 180° so text reads left-to-right)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "SM-2: EF ${String.format(Locale.US, "%.2f", card.item.savedWord.easeFactor)} • Lặp ${card.item.savedWord.repetitions} • Chu kỳ ${card.item.savedWord.intervalDays} ngày",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Bottom controls
        if (!isFlipped) {
            FilledTonalButton(
                onClick = onToggleFlip,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Lật thẻ xem đáp án")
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
