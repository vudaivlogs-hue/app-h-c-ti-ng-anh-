package com.enziidict.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.model.DictionaryEntry
import com.enziidict.app.core.model.WordFolders
import com.enziidict.app.ui.theme.EnziiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedWordLookupBottomSheet(
    queriedWord: String,
    isLoading: Boolean,
    entry: DictionaryEntry?,
    folderNames: List<String>,
    selectedFolderName: String,
    statusMessage: String?,
    onSpeak: (String, TtsAccent) -> Unit,
    onSelectFolder: (String) -> Unit,
    onSaveEntry: (DictionaryEntry) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        SharedWordLookupBottomSheetContent(
            queriedWord = queriedWord,
            isLoading = isLoading,
            entry = entry,
            folderNames = folderNames,
            selectedFolderName = selectedFolderName,
            statusMessage = statusMessage,
            onSpeak = onSpeak,
            onSelectFolder = onSelectFolder,
            onSaveEntry = onSaveEntry
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SharedWordLookupBottomSheetContent(
    queriedWord: String,
    isLoading: Boolean,
    entry: DictionaryEntry?,
    folderNames: List<String>,
    selectedFolderName: String,
    statusMessage: String?,
    onSpeak: (String, TtsAccent) -> Unit,
    onSelectFolder: (String) -> Unit,
    onSaveEntry: (DictionaryEntry) -> Unit
) {
    val normalizedFolders = folderNames.ifEmpty { listOf(WordFolders.DEFAULT) }
    val activeFolder = normalizedFolders.firstOrNull { it == selectedFolderName }
        ?: normalizedFolders.first()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Tra từ tại chỗ: \"$queriedWord\"",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        if (isLoading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Đang tra từ \"$queriedWord\"...")
            }
            return
        }

        if (entry == null) {
            Text(
                text = "Chưa tìm thấy mục từ \"$queriedWord\" trong từ điển offline.",
                style = MaterialTheme.typography.bodyMedium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onSpeak(queriedWord, TtsAccent.UK) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null) },
                    label = { Text("Nghe UK") }
                )
                AssistChip(
                    onClick = { onSpeak(queriedWord, TtsAccent.US) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null) },
                    label = { Text("Nghe US") }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            return
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = entry.word,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (entry.pos.isNotBlank()) {
                    PosPill(entry.pos)
                }
                entry.cefrLevel?.let { CefrPill(it) }
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IpaAudioPill(
                accentLabel = "UK",
                ipa = entry.ipaUk,
                onClick = { onSpeak(entry.word, TtsAccent.UK) }
            )
            IpaAudioPill(
                accentLabel = "US",
                ipa = entry.ipaUs,
                onClick = { onSpeak(entry.word, TtsAccent.US) }
            )
        }

        Text(
            text = entry.meaningVi,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (entry.examples.isNotEmpty()) {
            HorizontalDivider()
            entry.examples.take(2).forEach { ex ->
                Text("• ${ex.en}", style = MaterialTheme.typography.bodyMedium)
                if (ex.vi.isNotBlank()) {
                    Text(
                        "  ${ex.vi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (entry.synonyms.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                entry.synonyms.take(4).forEach { syn ->
                    SuggestionChip(onClick = {}, label = { Text(syn) })
                }
            }
        }

        HorizontalDivider()
        Text("Lưu vào thư mục Flashcard:", style = MaterialTheme.typography.labelLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            normalizedFolders.forEach { folder ->
                FilterChip(
                    selected = activeFolder == folder,
                    onClick = { onSelectFolder(folder) },
                    label = { Text(folder) }
                )
            }
        }

        Button(
            onClick = { onSaveEntry(entry) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lưu vào \"$activeFolder\"")
        }

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = EnziiTheme.semanticColors.onSuccessContainer,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
