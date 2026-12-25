package com.enziidict.app.feature.settings

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.enziidict.app.core.audio.EnziiSoundPlayer
import com.enziidict.app.core.audio.SoundEffectKind
import com.enziidict.app.core.network.AppThemeMode
import com.enziidict.app.core.network.DailyWordSource
import com.enziidict.app.core.network.GeminiModelCatalogService
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.UpdateDownloadState
import com.enziidict.app.ui.components.DuiMascotView
import com.enziidict.app.ui.components.MascotAction
import com.enziidict.app.ui.components.MascotMood
import com.enziidict.app.ui.components.MascotMotionLevel
import com.enziidict.app.ui.components.MascotState
import com.enziidict.app.ui.components.MascotVisualStyle
import java.io.File
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LearningGoalSettingsCard(
    state: SettingsUiState,
    onOpenGoalSetup: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Flag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lộ trình & Mục tiêu học tập",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = state.goalTrack.badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Text(
                text = "${state.goalTrack.titleVi} — ${state.goalTrack.subtitleVi}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Cam kết hằng ngày: ${state.dailyStudyMinutes} phút • ${state.dailyCardsGoal} thẻ SRS • ${state.dailyXpGoal} XP/ngày",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            if (state.recommendedTopicNames.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Chủ đề ưu tiên theo lộ trình:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.recommendedTopicNames.forEach { (lvl, topicName) ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = if (lvl != null) "$lvl · $topicName" else topicName,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            FilledTonalButton(
                onClick = onOpenGoalSetup,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Chỉnh sửa lộ trình & mục tiêu")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceAndMascotSettingsCard(
    state: SettingsUiState,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSetMascotAnimationsEnabled: (Boolean) -> Unit,
    onSelectMascotVisualStyle: (MascotVisualStyle) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Giao diện (Light / Dark Mode)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppThemeMode.entries.forEach { mode ->
                    val selected = state.themeMode == mode
                    if (selected) {
                        Button(
                            onClick = { onSelectThemeMode(mode) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(mode.labelVi, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectThemeMode(mode) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(mode.labelVi, maxLines = 1)
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            var previewMood by remember { mutableStateOf(MascotMood.HAPPY) }
            var previewAction by remember { mutableStateOf(MascotAction.WELCOME_WAVE) }
            var previewActionNonce by remember { mutableIntStateOf(1) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DuiMascotView(
                    state = MascotState(
                        mood = if (state.mascotAnimationsEnabled) previewMood else MascotMood.FOCUSED,
                        motionLevel = MascotMotionLevel.EXPRESSIVE,
                        action = previewAction,
                        actionTriggerKey = previewActionNonce
                    ),
                    size = 84.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Chuyển động linh vật chú Dúi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tách nền & diễn hoạt tương tác kiểu Duolingo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.mascotAnimationsEnabled,
                    onCheckedChange = onSetMascotAnimationsEnabled
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MascotVisualStyle.entries.forEach { style ->
                    val selected = state.mascotVisualStyle == style
                    if (selected) {
                        Button(
                            onClick = { onSelectMascotVisualStyle(style) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(style.labelVi, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onSelectMascotVisualStyle(style) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(style.labelVi, maxLines = 1)
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    MascotMood.HAPPY to "Vui vẻ",
                    MascotMood.INQUISITIVE to "Tò mò",
                    MascotMood.FOCUSED to "Tập trung",
                    MascotMood.SMART to "Học giả",
                    MascotMood.SLEEPY to "Buồn ngủ"
                ).forEach { (mood, label) ->
                    FilterChip(
                        selected = previewMood == mood && previewAction == MascotAction.IDLE,
                        onClick = {
                            previewMood = mood
                            previewAction = MascotAction.IDLE
                        },
                        label = { Text(label) }
                    )
                }
            }

            Text(
                text = "Thử động tác chú Dúi:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    MascotAction.WELCOME_WAVE,
                    MascotAction.CELEBRATE_JUMP,
                    MascotAction.STUDY_START,
                    MascotAction.LISTEN_GROOVE,
                    MascotAction.EXAM_CHEER,
                    MascotAction.THINKING_PEEK,
                    MascotAction.WRONG_OOPS,
                    MascotAction.TALKING_SPEAK
                ).forEach { actionItem ->
                    FilterChip(
                        selected = previewAction == actionItem,
                        onClick = {
                            previewAction = actionItem
                            previewActionNonce++
                        },
                        label = { Text(actionItem.labelVi) }
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Âm thanh phản hồi (SFX)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Nhạc hiệu nhẹ khi trả lời đúng/sai hoặc lật thẻ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.soundEffectsEnabled,
                    onCheckedChange = { enabled ->
                        onSetSoundEffectsEnabled(enabled)
                        if (enabled) {
                            EnziiSoundPlayer.play(SoundEffectKind.CORRECT)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NotificationsSettingsCard(
    state: SettingsUiState,
    context: Context,
    permissionDenied: Boolean,
    runWithNotificationPermission: (() -> Unit) -> Unit,
    onUpdateDailyReminder: (Boolean, Int, Int) -> Unit,
    onUpdateDailyWord: (Boolean, Int, DailyWordSource) -> Unit,
    onSendTestReminderNow: () -> Unit,
    onSendTestWordNotificationNow: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Nhắc nhở & Từ vựng mỗi ngày",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (permissionDenied && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mở Cài đặt Thông báo Android")
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nhắc học hằng ngày",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Chỉ nhắc nếu hôm nay bạn chưa học hoặc còn thẻ SRS đến hạn.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = state.dailyReminderEnabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            runWithNotificationPermission {
                                onUpdateDailyReminder(true, state.dailyReminderHour, state.dailyReminderMinute)
                            }
                        } else {
                            onUpdateDailyReminder(false, state.dailyReminderHour, state.dailyReminderMinute)
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Khung giờ nhắc:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(
                    onClick = {
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                runWithNotificationPermission {
                                    onUpdateDailyReminder(true, hour, minute)
                                }
                            },
                            state.dailyReminderHour,
                            state.dailyReminderMinute,
                            true
                        ).show()
                    }
                ) {
                    Icon(
                        Icons.Default.AccessTime,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        String.format(
                            Locale.US,
                            "%02d:%02d",
                            state.dailyReminderHour,
                            state.dailyReminderMinute
                        )
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(19 to 0, 20 to 0, 21 to 0, 22 to 0).forEach { (h, m) ->
                    val isSelected = state.dailyReminderHour == h && state.dailyReminderMinute == m
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            runWithNotificationPermission {
                                onUpdateDailyReminder(true, h, m)
                            }
                        },
                        label = { Text(String.format(Locale.US, "%02d:%02d", h, m)) }
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Từ vựng / Mẫu câu trong ngày",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Đẩy thông báo mở rộng (IPA, nghĩa Việt, ví dụ) để học nhanh.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = state.dailyWordEnabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            runWithNotificationPermission {
                                onUpdateDailyWord(true, state.dailyWordFrequency, state.dailyWordSource)
                            }
                        } else {
                            onUpdateDailyWord(false, state.dailyWordFrequency, state.dailyWordSource)
                        }
                    }
                )
            }

            Text(
                text = "Tần suất gửi mỗi ngày:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.dailyWordFrequency == 1,
                    onClick = {
                        runWithNotificationPermission {
                            onUpdateDailyWord(true, 1, state.dailyWordSource)
                        }
                    },
                    label = { Text("1 lần/ngày (08:30)") }
                )
                FilterChip(
                    selected = state.dailyWordFrequency >= 2,
                    onClick = {
                        runWithNotificationPermission {
                            onUpdateDailyWord(true, 2, state.dailyWordSource)
                        }
                    },
                    label = { Text("2 lần/ngày (08:30 & 13:00)") }
                )
            }

            Text(
                text = "Nguồn nội dung:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DailyWordSource.entries.forEach { src ->
                    FilterChip(
                        selected = state.dailyWordSource == src,
                        onClick = {
                            runWithNotificationPermission {
                                onUpdateDailyWord(true, state.dailyWordFrequency, src)
                            }
                        },
                        label = { Text(src.labelVi) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { runWithNotificationPermission { onSendTestReminderNow() } },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Thử nhắc học", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { runWithNotificationPermission { onSendTestWordNotificationNow() } },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Thử từ hôm nay", maxLines = 1)
                }
            }
        }
    }
}

@Composable
internal fun ApiKeySettingsCard(
    state: SettingsUiState,
    keyDraft: String,
    showKey: Boolean,
    onKeyDraftChange: (String) -> Unit,
    onToggleShowKey: () -> Unit,
    onSaveKey: () -> Unit,
    onVerifyAndRefresh: () -> Unit,
    onClearKey: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Gemini API Key cá nhân (BYOK)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isEncryptedStorage) {
                        "Lưu mã hóa AES-256 (EncryptedSharedPreferences) trên máy"
                    } else {
                        "Lưu cục bộ riêng tư trên thiết bị"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = keyDraft,
                onValueChange = onKeyDraftChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Gemini API Key") },
                placeholder = { Text("AIza...") },
                visualTransformation = if (showKey) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = onToggleShowKey) {
                        Icon(
                            if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Hiện/Ẩn API Key"
                        )
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSaveKey,
                    enabled = !state.isVerifyingKey,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Lưu Key")
                }
                FilledTonalButton(
                    onClick = onVerifyAndRefresh,
                    enabled = !state.isVerifyingKey
                ) {
                    if (state.isVerifyingKey) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Đang kiểm tra...")
                    } else {
                        Text("Kiểm tra & Tải model")
                    }
                }
                if (state.apiKey.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearKey,
                        enabled = !state.isVerifyingKey
                    ) {
                        Text("Xóa")
                    }
                }
            }

            state.keyVerificationMessage?.let { verifyMsg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.keyVerificationIsError) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    )
                ) {
                    Text(
                        text = verifyMsg,
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.keyVerificationIsError) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun GeminiModelSettingsCard(
    state: SettingsUiState,
    onSelectTextModel: (String) -> Unit,
    onSelectLiveModel: (String) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (state.discoveredTextModels.isNotEmpty()) {
                    "Model Gemini khả dụng (Đã đồng bộ)"
                } else {
                    "Model Gemini mặc định"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (state.discoveredTextModels.isNotEmpty()) {
                state.discoveredTextModels.take(8).forEachIndexed { idx, modelId ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTextModel(modelId) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.selectedModel == modelId,
                            onClick = { onSelectTextModel(modelId) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(modelId, fontWeight = FontWeight.SemiBold)
                            if (idx == 0) {
                                Text(
                                    text = "Gợi ý tốt nhất cho API Key hiện tại",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                GeminiModelPresets.ALL.forEach { (modelId, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTextModel(modelId) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.selectedModel == modelId,
                            onClick = { onSelectTextModel(modelId) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(modelId, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "Model Luyện nói AI (Gemini Live Audio)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (state.discoveredLiveModels.isNotEmpty()) {
                state.discoveredLiveModels.take(4).forEachIndexed { idx, fullModelName ->
                    val shortId = GeminiModelCatalogService.normalizeModelId(fullModelName)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLiveModel(fullModelName) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.selectedLiveModel == fullModelName,
                            onClick = { onSelectLiveModel(fullModelName) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(shortId, fontWeight = FontWeight.SemiBold)
                            if (idx == 0) {
                                Text(
                                    text = "Live Native Audio khuyên dùng",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = if (state.discoveredTextModels.isNotEmpty()) {
                        "API Key của bạn chưa bật model Live Audio WebSocket. Tab Nói AI tự dùng chế độ STT + Gemini + TTS."
                    } else {
                        "Mặc định: ${GeminiModelCatalogService.normalizeModelId(state.selectedLiveModel)} (Bấm \"Kiểm tra & Tải model\" sau khi lưu Key)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun OfflineMlKitSettingsCard(
    state: SettingsUiState,
    onDownloadPack: () -> Unit,
    onDeletePack: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Gói ngôn ngữ Offline (Google ML Kit)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (state.isMlKitPackDownloaded) {
                    "Đã tải gói Anh ↔ Việt offline"
                } else {
                    "Chưa tải gói Anh ↔ Việt (~30MB)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (state.isMlKitPackDownloaded) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onDownloadPack,
                    enabled = !state.isMlKitBusy,
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isMlKitBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (state.isMlKitPackDownloaded) "Cập nhật gói" else "Tải gói Anh – Việt")
                }

                OutlinedButton(
                    onClick = onDeletePack,
                    enabled = !state.isMlKitBusy && state.isMlKitPackDownloaded
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xóa gói")
                }
            }
        }
    }
}

@Composable
internal fun AppUpdateSettingsCard(
    state: SettingsUiState,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onInstallApk: (File) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cập nhật ứng dụng (GitHub Releases)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Phiên bản hiện tại: v${state.currentVersionName} (build ${state.currentVersionCode})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            state.updateStatusText?.let { statusText ->
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            val release = state.availableRelease
            if (release != null) {
                HorizontalDivider()
                val sizeText = if (release.apkSizeBytes > 0L) {
                    String.format(Locale.US, "%.1f MB", release.apkSizeBytes / (1024.0 * 1024.0))
                } else {
                    ""
                }
                Text(
                    text = listOf("Bản mới: v${release.versionName}", sizeText)
                        .filter { it.isNotEmpty() }
                        .joinToString(" • "),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (release.releaseNotes.isNotBlank()) {
                    Text(
                        text = release.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (val dl = state.downloadState) {
                is UpdateDownloadState.Downloading -> {
                    LinearProgressIndicator(
                        progress = { (dl.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "Đang tải: %d%% (%.1f / %.1f MB)",
                            dl.progressPercent,
                            dl.downloadedMb,
                            dl.totalMb
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                is UpdateDownloadState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallApk(dl.apkFile) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.InstallMobile, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cài đặt bản v${dl.versionName} ngay")
                    }
                }
                else -> Unit
            }

            val isDownloading = state.downloadState is UpdateDownloadState.Downloading
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCheckUpdates,
                    enabled = !state.isCheckingUpdate && !isDownloading,
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isCheckingUpdate) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("Kiểm tra cập nhật")
                }

                if (release != null && state.downloadState !is UpdateDownloadState.ReadyToInstall) {
                    Button(
                        onClick = onDownloadUpdate,
                        enabled = !isDownloading,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tải bản mới")
                    }
                }
            }
        }
    }
}

@Composable
internal fun FocusLockShortcutCard(onOpenFocusLock: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Focus App Lock (Khóa ứng dụng)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Button(
                onClick = onOpenFocusLock,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Thiết lập Focus App Lock")
            }
        }
    }
}

@Composable
internal fun BackupRestoreSettingsCard(
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Sao lưu & Khôi phục dữ liệu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExportBackup,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Xuất sao lưu", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onImportBackup,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Khôi phục", maxLines = 1)
                }
            }
        }
    }
}
