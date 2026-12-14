package com.enziidict.app.feature.writing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.rememberEnziiSoundEffects

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit = {},
    viewModel: WritingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sfx = rememberEnziiSoundEffects()
    val lifecycleOwner = LocalLifecycleOwner.current

    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshApiKeyStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.submitSequence) {
        if (state.submitSequence > 0) {
            sfx.playComplete()
        }
    }

    BackHandler(enabled = state.activePrompt != null) {
        viewModel.closePrompt()
    }
    BackHandler(enabled = state.activePrompt == null && state.selectedLevel != null) {
        viewModel.closeLevel()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val activePrompt = state.activePrompt
                    val selectedLevel = state.selectedLevel
                    when {
                        activePrompt != null -> {
                            Column {
                                Text(
                                    text = activePrompt.titleVi,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activePrompt.resolvedLevel.code} • ${activePrompt.taskType}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        selectedLevel != null -> {
                            Text(selectedLevel.groupTitleVi, fontWeight = FontWeight.ExtraBold)
                        }
                        else -> {
                            Text("Luyện viết", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when {
                                state.activePrompt != null -> viewModel.closePrompt()
                                state.selectedLevel != null -> viewModel.closeLevel()
                                else -> onBack()
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (state.activePrompt == null && state.prompts.isNotEmpty()) {
                        val selectedLevel = state.selectedLevel
                        val countLabel = if (selectedLevel != null) {
                            val list = state.filteredPrompts
                            val done = list.count { prompt ->
                                state.submissionsByPrompt[prompt.id].orEmpty().any { it.scorePercent > 0 }
                            }
                            "$done/${list.size} đề"
                        } else {
                            "${state.completedPromptCount}/${state.prompts.size} đề"
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = countLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val activePrompt = state.activePrompt
        when {
            activePrompt == null && state.selectedLevel == null -> {
                WritingLevelGridView(
                    state = state,
                    onOpenLevel = viewModel::openLevel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            activePrompt == null -> {
                WritingPromptListView(
                    prompts = state.filteredPrompts,
                    submissionsByPrompt = state.submissionsByPrompt,
                    isLoading = state.isLoading,
                    onOpenPrompt = viewModel::openPrompt,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
            else -> {
                WritingWorkspaceView(
                    prompt = activePrompt,
                    state = state,
                    onUpdateDraft = viewModel::updateDraft,
                    onAppendKeyword = viewModel::appendKeyword,
                    onToggleTranslation = viewModel::toggleTranslation,
                    onToggleHints = viewModel::toggleHints,
                    onToggleSampleAnswer = viewModel::toggleSampleAnswer,
                    onSubmitForFeedback = viewModel::submitForFeedback,
                    onSaveDraftOnly = viewModel::saveDraftOnly,
                    onRestoreSubmission = viewModel::restoreSubmission,
                    onDeleteSubmission = viewModel::deleteSubmission,
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        }
    }
}
