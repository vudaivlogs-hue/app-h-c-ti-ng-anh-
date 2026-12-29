package com.enziidict.app.feature.reading

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.feature.shadowing.ShadowingItem
import com.enziidict.app.ui.components.SharedWordLookupBottomSheetContent
import com.enziidict.app.ui.components.rememberEnziiHaptics

private val WORD_REGEX = Regex("[A-Za-z]+(?:['’-][A-Za-z]+)*")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(
    onBackToHome: (() -> Unit)? = null,
    onOpenShadowing: (ShadowingItem) -> Unit = {},
    viewModel: ReadingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = rememberEnziiHaptics()
    val lifecycleOwner = LocalLifecycleOwner.current
    var showCreateDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.stopSpeaking()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopSpeaking()
        }
    }

    BackHandler(enabled = state.activeArticle != null) {
        viewModel.closeArticle()
    }
    BackHandler(enabled = state.activeArticle == null && (state.selectedPackLevel != null || state.showCustomOnly)) {
        viewModel.closeLevel()
    }

    val activeArticle = state.activeArticle
    if (activeArticle == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = when {
                                state.showCustomOnly -> "Bài đọc tự tạo"
                                state.selectedPackLevel != null -> state.selectedPackLevel!!.groupTitleVi
                                else -> "Đọc song ngữ"
                            },
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                if (state.selectedPackLevel != null || state.showCustomOnly) {
                                    viewModel.closeLevel()
                                } else {
                                    onBackToHome?.invoke()
                                }
                            }
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.refreshApiKeyStatus()
                                viewModel.clearCreatorError()
                                showCreateDialog = true
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Tạo bài đọc")
                        }
                    }
                )
            }
        ) { padding ->
            if (state.selectedPackLevel == null && !state.showCustomOnly) {
                ReadingLevelGridView(
                    state = state,
                    onOpenLevel = viewModel::openLevel,
                    onOpenCustom = viewModel::openCustomArticles,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                ReadingArticleListView(
                    articles = state.articles,
                    onOpenArticle = viewModel::openArticle,
                    onDeleteCustomArticle = viewModel::deleteArticle,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            }
        }
    } else {
        BilingualReaderView(
            article = activeArticle,
            showVietnameseGlobal = state.showVietnameseGlobal,
            revealedParagraphIndices = state.revealedParagraphIndices,
            onBack = viewModel::closeArticle,
            onToggleGlobalVietnamese = viewModel::toggleGlobalVietnamese,
            onToggleParagraphVietnamese = viewModel::toggleParagraphVietnamese,
            onWordTapped = { w ->
                haptics.lightTap()
                viewModel.onWordTapped(w)
            },
            onSpeakParagraph = {
                haptics.lightTap()
                viewModel.speakText(it, TtsAccent.US, rate = 0.92f)
            },
            onShadowingParagraph = { paraIndex, en, vi ->
                haptics.lightTap()
                onOpenShadowing(
                    ShadowingItem(
                        id = "reading_${activeArticle.id}_$paraIndex",
                        sentenceEn = en,
                        meaningVi = vi,
                        sourceLabel = "Đọc ${activeArticle.cefrLevel} • Đoạn ${paraIndex + 1}",
                        keywordForSrs = en.split(" ").take(4).joinToString(" ")
                    )
                )
            },
            onMarkCompleted = {
                haptics.confirm()
                viewModel.markArticleProgress(activeArticle.id, 1f)
            }
        )
    }

    if (showCreateDialog) {
        CreateReadingArticleDialog(
            isCreating = state.isCreatingArticle,
            errorVi = state.creatorErrorVi,
            hasApiKey = state.hasApiKey,
            onDismiss = {
                viewModel.clearCreatorError()
                showCreateDialog = false
            },
            onCreateFromPaste = { title, lvl, text ->
                viewModel.createCustomArticle(title, lvl, text) { showCreateDialog = false }
            },
            onCreateWithAi = { topic, lvl ->
                viewModel.generateAiArticle(topic, lvl) { showCreateDialog = false }
            }
        )
    }

    val sheetState = state.lookupSheet
    if (sheetState != null) {
        val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissLookupSheet,
            sheetState = modalSheetState
        ) {
            SharedWordLookupBottomSheetContent(
                queriedWord = sheetState.tappedWord,
                isLoading = sheetState.isLoading,
                entry = sheetState.matches.firstOrNull(),
                folderNames = state.availableFolders,
                selectedFolderName = sheetState.selectedFolder,
                statusMessage = sheetState.saveStatusMessage,
                onSpeak = { word, accent ->
                    haptics.lightTap()
                    viewModel.speakText(word, accent, rate = 1.0f)
                },
                onSelectFolder = viewModel::selectSaveFolder,
                onSaveEntry = { entry ->
                    haptics.confirm()
                    viewModel.saveEntryToSelectedFolder(entry)
                }
            )
        }
    }
}

@Composable
private fun BilingualReaderView(
    article: BilingualArticleUi,
    showVietnameseGlobal: Boolean,
    revealedParagraphIndices: Set<Int>,
    onBack: () -> Unit,
    onToggleGlobalVietnamese: () -> Unit,
    onToggleParagraphVietnamese: (Int) -> Unit,
    onWordTapped: (String) -> Unit,
    onSpeakParagraph: (String) -> Unit,
    onShadowingParagraph: (index: Int, en: String, vi: String) -> Unit = { _, _, _ -> },
    onMarkCompleted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
                AssistChip(onClick = {}, label = { Text(article.cefrLevel) })
            }
            FilterChip(
                selected = showVietnameseGlobal,
                onClick = onToggleGlobalVietnamese,
                leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                label = { Text(if (showVietnameseGlobal) "Đang hiện dịch" else "Đang ẩn dịch") }
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
        ) {
            Text(
                text = "Chạm từ bất kỳ để tra nhanh & lưu Flashcard",
                modifier = Modifier.padding(10.dp),
                style = MaterialTheme.typography.bodySmall
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = article.titleEn,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (showVietnameseGlobal) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = article.titleVi,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            itemsIndexed(article.paragraphs) { index, para ->
                val showParaVi = showVietnameseGlobal || (index in revealedParagraphIndices)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TappableEnglishParagraph(
                            text = para.en,
                            onWordTapped = onWordTapped
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onSpeakParagraph(para.en) }) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Nghe đoạn ${index + 1}")
                                }
                                TextButton(onClick = { onShadowingParagraph(index, para.en, para.vi) }) {
                                    Text("Shadowing")
                                }
                            }
                            if (!showVietnameseGlobal) {
                                TextButton(onClick = { onToggleParagraphVietnamese(index) }) {
                                    Text(if (showParaVi) "Ẩn dịch" else "Xem dịch")
                                }
                            }
                        }

                        if (showParaVi) {
                            HorizontalDivider()
                            Text(
                                text = para.vi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = onMarkCompleted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (article.readProgress >= 1f) "Đã hoàn thành bài đọc" else "Đánh dấu đã đọc xong")
                }
            }
        }
    }
}

@Composable
private fun TappableEnglishParagraph(
    text: String,
    onWordTapped: (String) -> Unit
) {
    val highlightColor = MaterialTheme.colorScheme.onSurface
    val pressedColor = MaterialTheme.colorScheme.primary

    val annotated = remember(text, highlightColor, pressedColor) {
        buildAnnotatedString {
            var cursor = 0
            for (match in WORD_REGEX.findAll(text)) {
                val start = match.range.first
                val end = match.range.last + 1
                if (start > cursor) {
                    append(text.substring(cursor, start))
                }
                val word = match.value
                pushLink(
                    LinkAnnotation.Clickable(
                        tag = word,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = highlightColor,
                                textDecoration = TextDecoration.None
                            ),
                            pressedStyle = SpanStyle(
                                color = pressedColor,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        ),
                        linkInteractionListener = { onWordTapped(word) }
                    )
                )
                append(word)
                pop()
                cursor = end
            }
            if (cursor < text.length) {
                append(text.substring(cursor))
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp)
    )
}

