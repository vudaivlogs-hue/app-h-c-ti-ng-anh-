package com.enziidict.app.feature.srs

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.rememberEnziiSoundEffects
import com.enziidict.app.core.model.ReviewGrade
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.FOLDER_COLOR_PALETTE
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.mascotStateForVocabFilter
import com.enziidict.app.ui.components.parseFolderColor
import com.enziidict.app.ui.components.rememberEnziiHaptics

@Composable
fun FlashcardScreen(
    autoStartDueReview: Boolean = false,
    onAutoStartDueReviewConsumed: () -> Unit = {},
    onOpenLearningSummary: () -> Unit = {},
    viewModel: SrsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    val sfx = rememberEnziiSoundEffects()
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var renamingFolder by remember { mutableStateOf<WordFolderUi?>(null) }

    LaunchedEffect(state.sessionCompleted) {
        if (state.sessionCompleted) {
            sfx.playComplete()
        }
    }

    BackHandler(enabled = state.activeReviewTitle != null) {
        viewModel.exitReviewSession()
    }

    BackHandler(enabled = state.activeReviewTitle == null && state.expandedLevelCode != null) {
        viewModel.closeLevelGroup()
    }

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
            recallMode = state.recallMode,
            recallInput = state.recallInput,
            recallSubmitted = state.recallSubmitted,
            recallWasCorrect = state.recallWasCorrect,
            onRecallInputChange = viewModel::onRecallInputChange,
            onSubmitRecall = {
                if (state.recallInput.isNotBlank()) {
                    val matched = viewModel.submitRecallAnswer()
                    haptics.confirm()
                    if (matched) {
                        sfx.playCorrect()
                    } else {
                        sfx.playWrong()
                    }
                }
            },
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
                if (!state.isFlipped) {
                    if (state.recallSubmitted) {
                        haptics.lightTap()
                        sfx.playFlip()
                        viewModel.toggleFlip()
                    } else if (state.recallInput.isNotBlank()) {
                        val matched = viewModel.submitRecallAnswer()
                        haptics.confirm()
                        if (matched) {
                            sfx.playCorrect()
                        } else {
                            sfx.playWrong()
                        }
                    } else {
                        haptics.lightTap()
                        sfx.playWrong()
                    }
                } else {
                    haptics.lightTap()
                    sfx.playFlip()
                    viewModel.toggleFlip()
                }
            },
            onSpeak = { w, a ->
                haptics.lightTap()
                viewModel.speakWord(w, a)
            },
            onGrade = { grade ->
                haptics.confirm()
                if (grade == ReviewGrade.AGAIN) {
                    sfx.playWrong()
                } else {
                    sfx.playCorrect()
                }
                viewModel.gradeCurrentCard(grade)
            }
        )
    } else {
        val activeGroup = state.expandedLevelCode?.let { code ->
            state.levelGroups.firstOrNull { it.level.code == code }
        }
        if (activeGroup != null) {
            LevelTopicsGridScreen(
                group = activeGroup,
                isLoading = state.loadingLevelCode == activeGroup.level.code,
                onBack = viewModel::closeLevelGroup,
                onStudyGroup = {
                    haptics.confirm()
                    viewModel.startLevelGroupStudy(activeGroup.level)
                },
                onStudyTopic = { folderId ->
                    haptics.confirm()
                    viewModel.startBuiltInTopicStudy(folderId)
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
                onOpenLevelGroup = { levelCode ->
                    haptics.lightTap()
                    viewModel.toggleExpandLevelGroup(levelCode)
                }
            )
        }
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
                        placeholder = { Text("Tên thư mục...") }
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
    onOpenLevelGroup: (String) -> Unit
) {
    val mascotState = mascotStateForVocabFilter(state.expandedLevelCode)
    val selectedFolder = state.personalFolders.firstOrNull { it.id == state.selectedFolderId }
    val activeTitle = selectedFolder?.name ?: "Tất cả"
    val activeTotalCount = selectedFolder?.totalCount ?: state.personalTotalCards
    val canStudyPersonal = if (selectedFolder != null) activeTotalCount > 0 else state.dueCount > 0
    val levelRows = remember(state.levelGroups) { state.levelGroups.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        state = mascotState.copy(
                            motionLevel = MascotMotionLevel.STANDARD,
                            action = MascotAction.STUDY_START,
                            actionTriggerKey = 1
                        ),
                        size = 48.dp
                    )
                    Text(
                        text = "Sổ tay & Flashcard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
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

        item(key = "personal_folders_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Thư mục của tôi",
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
                        accentColor = MaterialTheme.colorScheme.primary,
                        selected = state.selectedFolderId == null,
                        onClick = { onSelectPersonalFolder(null) }
                    )
                }
                items(state.personalFolders, key = { it.id }) { folder ->
                    FolderFilterCard(
                        title = folder.name,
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
                Text(
                    text = activeTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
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
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ôn tập")
                    }
                }
            }
        }

        item(key = "builtin_groups_header") {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Text(
                    text = "Kho chủ đề",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(
            items = levelRows,
            key = { row -> row.joinToString("_") { it.level.code } }
        ) { rowGroups ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowGroups.forEach { group ->
                    LevelGridTile(
                        group = group,
                        onClick = { onOpenLevelGroup(group.level.code) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowGroups.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
