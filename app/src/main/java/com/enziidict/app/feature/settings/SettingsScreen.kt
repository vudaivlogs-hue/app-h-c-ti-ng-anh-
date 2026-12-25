package com.enziidict.app.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.notification.EnziiNotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenFocusLock: () -> Unit = {},
    onOpenGoalSetup: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var keyDraft by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var showKey by remember { mutableStateOf(false) }

    var pendingPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            pendingPermissionAction?.invoke()
        } else {
            permissionDenied = true
            viewModel.notifyNotificationPermissionDenied()
        }
        pendingPermissionAction = null
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(context, uri)
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreBackupFromUri(context, uri)
        }
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !EnziiNotificationHelper.hasNotificationPermission(context)
        ) {
            pendingPermissionAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            permissionDenied = false
            action()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cài đặt Enzii Dict") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.statusMessage?.let { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Text(
                        text = msg,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            state.errorMessage?.let { err ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = err,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            LearningGoalSettingsCard(
                state = state,
                onOpenGoalSetup = onOpenGoalSetup
            )

            AppearanceAndMascotSettingsCard(
                state = state,
                onSelectThemeMode = viewModel::selectThemeMode,
                onSetMascotAnimationsEnabled = viewModel::setMascotAnimationsEnabled,
                onSelectMascotVisualStyle = viewModel::selectMascotVisualStyle,
                onSetSoundEffectsEnabled = viewModel::setSoundEffectsEnabled
            )

            NotificationsSettingsCard(
                state = state,
                context = context,
                permissionDenied = permissionDenied,
                runWithNotificationPermission = ::runWithNotificationPermission,
                onUpdateDailyReminder = viewModel::updateDailyReminder,
                onUpdateDailyWord = viewModel::updateDailyWord,
                onSendTestReminderNow = viewModel::sendTestReminderNow,
                onSendTestWordNotificationNow = viewModel::sendTestWordNotificationNow
            )

            ApiKeySettingsCard(
                state = state,
                keyDraft = keyDraft,
                showKey = showKey,
                onKeyDraftChange = { keyDraft = it },
                onToggleShowKey = { showKey = !showKey },
                onSaveKey = { viewModel.saveApiKey(keyDraft) },
                onVerifyAndRefresh = { viewModel.verifyApiKeyAndRefreshModels(keyDraft) },
                onClearKey = {
                    keyDraft = ""
                    viewModel.clearApiKey()
                }
            )

            GeminiModelSettingsCard(
                state = state,
                onSelectTextModel = viewModel::selectGeminiModel,
                onSelectLiveModel = viewModel::selectGeminiLiveModel
            )

            OfflineMlKitSettingsCard(
                state = state,
                onDownloadPack = viewModel::downloadMlKitPack,
                onDeletePack = viewModel::deleteMlKitPack
            )

            AppUpdateSettingsCard(
                state = state,
                onCheckUpdates = viewModel::checkForUpdates,
                onDownloadUpdate = viewModel::downloadAndPrepareUpdate,
                onInstallApk = { apkFile ->
                    if (viewModel.canInstallPackages()) {
                        context.startActivity(viewModel.createInstallIntent(apkFile))
                    } else {
                        viewModel.notifyNeedInstallPermission()
                        context.startActivity(viewModel.createInstallPermissionIntent())
                    }
                }
            )

            FocusLockShortcutCard(onOpenFocusLock = onOpenFocusLock)

            BackupRestoreSettingsCard(
                onExportBackup = { exportBackupLauncher.launch("enzii_dict_backup.json") },
                onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
