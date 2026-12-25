package com.enziidict.app.feature.settings

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enziidict.app.BuildConfig
import com.enziidict.app.core.backup.EnziiBackupManager
import com.enziidict.app.core.model.LearningGoalDefaults
import com.enziidict.app.core.model.LearningGoalTrack
import com.enziidict.app.core.network.AppReleaseInfo
import com.enziidict.app.core.network.AppThemeMode
import com.enziidict.app.core.network.AppUpdateManager
import com.enziidict.app.core.network.DailyWordSource
import com.enziidict.app.core.network.GeminiModelCatalogService
import com.enziidict.app.core.network.GeminiModelPresets
import com.enziidict.app.core.network.ModelDiscoveryOutcome
import com.enziidict.app.core.network.OfflineMlKitTranslator
import com.enziidict.app.core.network.SecureApiKeyStore
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.core.network.UpdateCheckOutcome
import com.enziidict.app.core.network.UpdateDownloadState
import com.enziidict.app.core.network.UserSettings
import com.enziidict.app.core.notification.PreviewNotificationKind
import com.enziidict.app.core.notification.StudyNotificationScheduler
import com.enziidict.app.data.local.dao.WordFolderDao
import com.enziidict.app.data.local.dao.WordFolderWithCount
import com.enziidict.app.ui.components.MascotVisualStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject

data class SettingsUiState(
    val apiKey: String = "",
    val isEncryptedStorage: Boolean = true,
    val selectedModel: String = GeminiModelPresets.FLASH_25,
    val selectedLiveModel: String = GeminiModelPresets.DEFAULT_LIVE_MODEL,
    val discoveredTextModels: List<String> = emptyList(),
    val discoveredLiveModels: List<String> = emptyList(),
    val isVerifyingKey: Boolean = false,
    val keyVerificationMessage: String? = null,
    val keyVerificationIsError: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val mascotAnimationsEnabled: Boolean = true,
    val mascotVisualStyle: MascotVisualStyle = MascotVisualStyle.VECTOR_ANIMATED,
    val soundEffectsEnabled: Boolean = true,
    val isMlKitPackDownloaded: Boolean = false,
    val isMlKitBusy: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val currentVersionName: String = BuildConfig.VERSION_NAME,
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val isCheckingUpdate: Boolean = false,
    val availableRelease: AppReleaseInfo? = null,
    val updateStatusText: String? = null,
    val downloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderHour: Int = 20,
    val dailyReminderMinute: Int = 0,
    val dailyWordEnabled: Boolean = false,
    val dailyWordFrequency: Int = 1,
    val dailyWordSource: DailyWordSource = DailyWordSource.MIXED,
    val goalTrack: LearningGoalTrack = LearningGoalTrack.COMMUNICATION_B1_B2,
    val dailyStudyMinutes: Int = LearningGoalDefaults.DEFAULT_STUDY_MINUTES,
    val dailyCardsGoal: Int = LearningGoalDefaults.DEFAULT_DAILY_CARDS,
    val dailyXpGoal: Int = LearningGoalDefaults.dailyXpGoalFor(
        LearningGoalDefaults.DEFAULT_STUDY_MINUTES,
        LearningGoalDefaults.DEFAULT_DAILY_CARDS
    ),
    val recommendedTopicNames: List<Pair<String?, String>> = emptyList()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val secureApiKeyStore: SecureApiKeyStore,
    private val settingsDataStore: SettingsDataStore,
    private val geminiModelCatalogService: GeminiModelCatalogService,
    private val mlKitTranslator: OfflineMlKitTranslator,
    private val appUpdateManager: AppUpdateManager,
    private val notificationScheduler: StudyNotificationScheduler,
    private val backupManager: EnziiBackupManager,
    wordFolderDao: WordFolderDao
) : ViewModel() {

    private val mlKitDownloadedFlow = MutableStateFlow(false)
    private val mlKitBusyFlow = MutableStateFlow(false)
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private val errorMessageFlow = MutableStateFlow<String?>(null)

    private val checkingUpdateFlow = MutableStateFlow(false)
    private val availableReleaseFlow = MutableStateFlow<AppReleaseInfo?>(null)
    private val updateStatusTextFlow = MutableStateFlow<String?>(null)
    private val downloadStateFlow = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)

    private val isVerifyingKeyFlow = MutableStateFlow(false)
    private val keyVerificationMessageFlow = MutableStateFlow<String?>(null)
    private val keyVerificationIsErrorFlow = MutableStateFlow(false)

    private data class KeyVerifySnapshot(
        val isVerifying: Boolean,
        val message: String?,
        val isError: Boolean
    )

    private val keyVerifyFlow = combine(
        isVerifyingKeyFlow,
        keyVerificationMessageFlow,
        keyVerificationIsErrorFlow
    ) { verifying, msg, err ->
        KeyVerifySnapshot(verifying, msg, err)
    }

    private val foldersFlow = wordFolderDao.observeFoldersWithCounts(System.currentTimeMillis() + 60_000L)

    private val coreSettingsFlow = combine(
        settingsDataStore.settingsFlow,
        foldersFlow
    ) { settings, folders ->
        settings to folders
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        secureApiKeyStore.apiKeyFlow,
        coreSettingsFlow,
        mlKitDownloadedFlow,
        mlKitBusyFlow,
        statusMessageFlow,
        errorMessageFlow,
        checkingUpdateFlow,
        availableReleaseFlow,
        updateStatusTextFlow,
        downloadStateFlow,
        keyVerifyFlow
    ) { values ->
        val apiKey = values[0] as String
        @Suppress("UNCHECKED_CAST")
        val settingsAndFolders = values[1] as Pair<UserSettings, List<WordFolderWithCount>>
        val settings = settingsAndFolders.first
        val folders = settingsAndFolders.second
        val downloaded = values[2] as Boolean
        val busy = values[3] as Boolean
        val status = values[4] as String?
        val error = values[5] as String?
        val checkingUpdate = values[6] as Boolean
        val release = values[7] as AppReleaseInfo?
        val updateText = values[8] as String?
        val downloadState = values[9] as UpdateDownloadState
        val keyVerify = values[10] as KeyVerifySnapshot

        val preferredLevels = settings.goalTrack.levelCodes
        val builtInTopics = folders.filter { it.folder.isBuiltIn }
        val recommended = builtInTopics
            .filter { item ->
                val lvl = item.folder.cefrLevel?.trim()?.uppercase()
                lvl != null && lvl in preferredLevels
            }
            .sortedWith(
                compareBy<WordFolderWithCount> { preferredLevels.indexOf(it.folder.cefrLevel?.trim()?.uppercase()) }
                    .thenBy { it.folder.id }
            )
            .take(4)
            .ifEmpty { builtInTopics.take(4) }
            .map { it.folder.cefrLevel to it.folder.name }

        SettingsUiState(
            apiKey = apiKey,
            isEncryptedStorage = secureApiKeyStore.isEncryptedStorage,
            selectedModel = settings.geminiModel,
            selectedLiveModel = settings.geminiLiveModel,
            discoveredTextModels = settings.discoveredTextModels,
            discoveredLiveModels = settings.discoveredLiveModels,
            isVerifyingKey = keyVerify.isVerifying,
            keyVerificationMessage = keyVerify.message,
            keyVerificationIsError = keyVerify.isError,
            themeMode = settings.themeMode,
            mascotAnimationsEnabled = settings.mascotAnimationsEnabled,
            mascotVisualStyle = settings.mascotVisualStyle,
            soundEffectsEnabled = settings.soundEffectsEnabled,
            isMlKitPackDownloaded = downloaded,
            isMlKitBusy = busy,
            statusMessage = status,
            errorMessage = error,
            currentVersionName = BuildConfig.VERSION_NAME,
            currentVersionCode = BuildConfig.VERSION_CODE,
            isCheckingUpdate = checkingUpdate,
            availableRelease = release,
            updateStatusText = updateText,
            downloadState = downloadState,
            dailyReminderEnabled = settings.dailyReminderEnabled,
            dailyReminderHour = settings.dailyReminderHour,
            dailyReminderMinute = settings.dailyReminderMinute,
            dailyWordEnabled = settings.dailyWordEnabled,
            dailyWordFrequency = settings.dailyWordFrequency,
            dailyWordSource = settings.dailyWordSource,
            goalTrack = settings.goalTrack,
            dailyStudyMinutes = settings.dailyStudyMinutes,
            dailyCardsGoal = settings.dailyCardsGoal,
            dailyXpGoal = LearningGoalDefaults.dailyXpGoalFor(
                studyMinutes = settings.dailyStudyMinutes,
                dailyCards = settings.dailyCardsGoal
            ),
            recommendedTopicNames = recommended
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    init {
        refreshMlKitPackStatus()
    }

    fun refreshMlKitPackStatus() {
        viewModelScope.launch {
            mlKitDownloadedFlow.value = mlKitTranslator.isEnViPackDownloaded()
        }
    }

    fun updateDailyReminder(
        enabled: Boolean,
        hour: Int = uiState.value.dailyReminderHour,
        minute: Int = uiState.value.dailyReminderMinute
    ) {
        viewModelScope.launch {
            settingsDataStore.saveDailyReminderConfig(enabled, hour, minute)
            val updated = settingsDataStore.settingsFlow.first()
            notificationScheduler.syncSchedules(updated)
            errorMessageFlow.value = null
            statusMessageFlow.value = if (enabled) {
                String.format(
                    Locale.US,
                    "Đã bật nhắc học hằng ngày lúc %02d:%02d.",
                    updated.dailyReminderHour,
                    updated.dailyReminderMinute
                )
            } else {
                "Đã tắt thông báo nhắc học hằng ngày."
            }
        }
    }

    fun updateDailyWord(
        enabled: Boolean,
        frequency: Int = uiState.value.dailyWordFrequency,
        source: DailyWordSource = uiState.value.dailyWordSource
    ) {
        viewModelScope.launch {
            settingsDataStore.saveDailyWordConfig(enabled, frequency, source)
            val updated = settingsDataStore.settingsFlow.first()
            notificationScheduler.syncSchedules(updated)
            errorMessageFlow.value = null
            statusMessageFlow.value = if (enabled) {
                val freqLabel = if (updated.dailyWordFrequency >= 2) {
                    "2 lần/ngày (08:30 & 13:00)"
                } else {
                    "1 lần/ngày (08:30)"
                }
                "Đã bật Từ vựng/Mẫu câu mỗi ngày: $freqLabel • ${updated.dailyWordSource.labelVi}."
            } else {
                "Đã tắt thông báo Từ vựng / Mẫu câu trong ngày."
            }
        }
    }

    fun sendTestReminderNow() {
        notificationScheduler.triggerPreviewNow(PreviewNotificationKind.REMINDER)
        errorMessageFlow.value = null
        statusMessageFlow.value = "Đã gửi yêu cầu thông báo nhắc học thử — hãy kéo thanh trạng thái để xem."
    }

    fun sendTestWordNotificationNow() {
        notificationScheduler.triggerPreviewNow(PreviewNotificationKind.WORD_OR_SENTENCE)
        errorMessageFlow.value = null
        statusMessageFlow.value = "Đã gửi thông báo Từ vựng / Mẫu câu hôm nay — chạm vào để mở thẳng chi tiết."
    }

    fun notifyNotificationPermissionDenied() {
        statusMessageFlow.value = null
        errorMessageFlow.value =
            "Bạn chưa cấp quyền Thông báo (POST_NOTIFICATIONS). Hãy bật quyền trong Cài đặt ứng dụng Android để nhận nhắc học."
    }

    fun checkForUpdates() {
        if (checkingUpdateFlow.value) return
        viewModelScope.launch {
            checkingUpdateFlow.value = true
            updateStatusTextFlow.value = "Đang kiểm tra bản phát hành mới từ GitHub..."
            when (val outcome = appUpdateManager.checkLatestRelease()) {
                is UpdateCheckOutcome.UpdateAvailable -> {
                    availableReleaseFlow.value = outcome.release
                    updateStatusTextFlow.value = "Đã có phiên bản mới v${outcome.release.versionName}!"
                }
                is UpdateCheckOutcome.UpToDate -> {
                    availableReleaseFlow.value = null
                    updateStatusTextFlow.value = "Bạn đang dùng phiên bản mới nhất (v${outcome.currentVersion})."
                }
                is UpdateCheckOutcome.NoReleaseYet -> {
                    availableReleaseFlow.value = null
                    updateStatusTextFlow.value = outcome.messageVi
                }
                is UpdateCheckOutcome.Error -> {
                    updateStatusTextFlow.value = outcome.messageVi
                }
            }
            checkingUpdateFlow.value = false
        }
    }

    fun downloadAndPrepareUpdate() {
        val release = availableReleaseFlow.value ?: return
        if (downloadStateFlow.value is UpdateDownloadState.Downloading) return

        viewModelScope.launch {
            val totalMb = release.apkSizeBytes / (1024.0 * 1024.0)
            downloadStateFlow.value = UpdateDownloadState.Downloading(0, 0.0, totalMb)
            updateStatusTextFlow.value = "Đang tải bản cập nhật v${release.versionName}..."

            val result = appUpdateManager.downloadApk(release) { pct, dlMb, totMb ->
                downloadStateFlow.value = UpdateDownloadState.Downloading(pct, dlMb, totMb)
            }
            result.onSuccess { file ->
                downloadStateFlow.value = UpdateDownloadState.ReadyToInstall(file, release.versionName)
                updateStatusTextFlow.value = "Đã tải xong v${release.versionName}. Bấm Cài đặt để cập nhật giữ nguyên dữ liệu."
            }.onFailure { err ->
                val msg = "Tải bản cập nhật thất bại: ${err.localizedMessage ?: "Lỗi mạng"}"
                downloadStateFlow.value = UpdateDownloadState.Failed(msg)
                updateStatusTextFlow.value = msg
            }
        }
    }

    fun canInstallPackages(): Boolean = appUpdateManager.canRequestPackageInstalls()

    fun createInstallIntent(apkFile: File): Intent = appUpdateManager.createInstallApkIntent(apkFile)

    fun createInstallPermissionIntent(): Intent = appUpdateManager.createUnknownSourcesSettingsIntent()

    fun notifyNeedInstallPermission() {
        updateStatusTextFlow.value =
            "Vui lòng bật \"Cho phép từ nguồn này\" trong Cài đặt vừa mở, sau đó quay lại bấm \"Cài đặt ngay\"."
    }

    fun saveApiKey(rawKey: String) {
        val cleaned = rawKey.trim()
        secureApiKeyStore.saveApiKey(cleaned)
        errorMessageFlow.value = null
        if (cleaned.isNotEmpty()) {
            statusMessageFlow.value = "Đã mã hóa và lưu Gemini API Key — đang kiểm tra danh sách model khả dụng..."
            verifyApiKeyAndRefreshModels(cleaned)
        } else {
            keyVerificationMessageFlow.value = null
            keyVerificationIsErrorFlow.value = false
            viewModelScope.launch {
                settingsDataStore.saveDiscoveredModels(emptyList(), emptyList())
            }
            statusMessageFlow.value = "Đã xóa Gemini API Key."
        }
    }

    fun clearApiKey() {
        secureApiKeyStore.clearApiKey()
        errorMessageFlow.value = null
        keyVerificationMessageFlow.value = null
        keyVerificationIsErrorFlow.value = false
        viewModelScope.launch {
            settingsDataStore.saveDiscoveredModels(emptyList(), emptyList())
        }
        statusMessageFlow.value = "Đã xóa Gemini API Key khỏi thiết bị."
    }

    fun verifyApiKeyAndRefreshModels(overrideKey: String? = null) {
        if (isVerifyingKeyFlow.value) return
        val keyToCheck = (overrideKey ?: secureApiKeyStore.getApiKey()).trim()
        if (keyToCheck.isEmpty()) {
            keyVerificationIsErrorFlow.value = true
            keyVerificationMessageFlow.value = "Vui lòng nhập hoặc dán Gemini API Key trước khi kiểm tra."
            return
        }

        viewModelScope.launch {
            isVerifyingKeyFlow.value = true
            keyVerificationIsErrorFlow.value = false
            keyVerificationMessageFlow.value = "Đang kiểm tra API Key với máy chủ Google..."

            when (val outcome = geminiModelCatalogService.discoverModels(keyToCheck, forceRefresh = true)) {
                is ModelDiscoveryOutcome.Success -> {
                    val catalog = outcome.catalog
                    val textIds = catalog.textModels.map { it.id }
                    val liveFullNames = catalog.liveAudioModels.map { it.fullName }
                    settingsDataStore.saveDiscoveredModels(textIds, liveFullNames)

                    val currentSettings = settingsDataStore.settingsFlow.first()
                    val currentTextId = GeminiModelCatalogService.normalizeModelId(currentSettings.geminiModel)
                    var activeTextModel = currentTextId
                    if (textIds.isNotEmpty() && !textIds.contains(currentTextId)) {
                        val recommended = catalog.recommendedTextModel ?: textIds.first()
                        settingsDataStore.saveGeminiModel(recommended)
                        activeTextModel = recommended
                    }

                    val currentLiveName = GeminiModelCatalogService.normalizeFullModelName(currentSettings.geminiLiveModel)
                    var activeLiveModel = currentLiveName
                    if (liveFullNames.isNotEmpty() && !liveFullNames.contains(currentLiveName)) {
                        val recommendedLive = catalog.recommendedLiveModel ?: liveFullNames.first()
                        settingsDataStore.saveGeminiLiveModel(recommendedLive)
                        activeLiveModel = recommendedLive
                    }

                    keyVerificationIsErrorFlow.value = false
                    val liveSummary = if (liveFullNames.isNotEmpty()) {
                        "${liveFullNames.size} model Live Audio (đang chọn: ${GeminiModelCatalogService.normalizeModelId(activeLiveModel)})"
                    } else {
                        "0 model Live Audio (app tự dùng chế độ AI Giọng nói STT + TTS)"
                    }
                    keyVerificationMessageFlow.value =
                        "Key hợp lệ! Tìm thấy ${textIds.size} model văn bản (đang chọn: $activeTextModel) và $liveSummary."
                    statusMessageFlow.value = "Đã đồng bộ ${textIds.size} model Gemini từ API Key của bạn."
                }
                ModelDiscoveryOutcome.MissingApiKey -> {
                    keyVerificationIsErrorFlow.value = true
                    keyVerificationMessageFlow.value = "Chưa có Gemini API Key."
                }
                is ModelDiscoveryOutcome.NetworkError -> {
                    keyVerificationIsErrorFlow.value = true
                    keyVerificationMessageFlow.value = outcome.messageVi
                }
                is ModelDiscoveryOutcome.ApiError -> {
                    keyVerificationIsErrorFlow.value = true
                    keyVerificationMessageFlow.value = outcome.messageVi
                }
            }
            isVerifyingKeyFlow.value = false
        }
    }

    fun selectGeminiModel(model: String) {
        val cleaned = GeminiModelCatalogService.normalizeModelId(model)
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            settingsDataStore.saveGeminiModel(cleaned)
            errorMessageFlow.value = null
            statusMessageFlow.value = "Đã đặt model mặc định: $cleaned"
        }
    }

    fun selectGeminiLiveModel(model: String) {
        val cleaned = GeminiModelCatalogService.normalizeFullModelName(model)
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            settingsDataStore.saveGeminiLiveModel(cleaned)
            errorMessageFlow.value = null
            statusMessageFlow.value = "Đã đặt model Luyện nói Live: ${GeminiModelCatalogService.normalizeModelId(cleaned)}"
        }
    }

    fun selectThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsDataStore.saveThemeMode(mode)
            statusMessageFlow.value = "Đã chuyển giao diện: ${mode.labelVi}"
        }
    }

    fun setMascotAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.saveMascotAnimationsEnabled(enabled)
            statusMessageFlow.value = if (enabled) {
                "Đã bật chuyển động linh vật chú Dúi."
            } else {
                "Đã tắt chuyển động linh vật chú Dúi để giữ tĩnh tối đa."
            }
        }
    }

    fun selectMascotVisualStyle(style: MascotVisualStyle) {
        viewModelScope.launch {
            settingsDataStore.saveMascotVisualStyle(style)
            statusMessageFlow.value = "Đã chọn kiểu linh vật chú Dúi: ${style.labelVi}."
        }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.saveSoundEffectsEnabled(enabled)
            statusMessageFlow.value = if (enabled) {
                "Đã bật âm thanh phản hồi khi học."
            } else {
                "Đã tắt âm thanh phản hồi (SFX)."
            }
        }
    }

    fun downloadMlKitPack() {
        if (mlKitBusyFlow.value) return
        viewModelScope.launch {
            mlKitBusyFlow.value = true
            errorMessageFlow.value = null
            statusMessageFlow.value = "Đang tải gói ngôn ngữ offline Anh – Việt (~30MB)..."
            val result = mlKitTranslator.downloadEnViPack()
            mlKitBusyFlow.value = false
            mlKitDownloadedFlow.value = mlKitTranslator.isEnViPackDownloaded()
            result.onSuccess {
                statusMessageFlow.value = "Đã tải xong gói ngôn ngữ offline Anh – Việt (ML Kit)."
            }.onFailure { err ->
                statusMessageFlow.value = null
                errorMessageFlow.value =
                    "Không thể tải gói offline (kiểm tra kết nối mạng): ${err.localizedMessage ?: "Lỗi mạng"}"
            }
        }
    }

    fun deleteMlKitPack() {
        if (mlKitBusyFlow.value) return
        viewModelScope.launch {
            mlKitBusyFlow.value = true
            errorMessageFlow.value = null
            val result = mlKitTranslator.deleteEnViPack()
            mlKitBusyFlow.value = false
            mlKitDownloadedFlow.value = mlKitTranslator.isEnViPackDownloaded()
            result.onSuccess {
                statusMessageFlow.value = "Đã xóa gói ngôn ngữ offline Anh – Việt để giải phóng bộ nhớ."
            }.onFailure { err ->
                errorMessageFlow.value = "Không thể xóa gói offline: ${err.localizedMessage ?: "Lỗi không xác định"}"
            }
        }
    }

    fun exportBackupToUri(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch {
            errorMessageFlow.value = null
            runCatching {
                val payloadJson = backupManager.exportToJson()
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payloadJson.toByteArray(Charsets.UTF_8))
                    } ?: error("Không thể mở file đích.")
                }
            }.onSuccess {
                statusMessageFlow.value = "Đã xuất sao lưu dữ liệu thành công (không chứa API Key)."
            }.onFailure { err ->
                statusMessageFlow.value = null
                errorMessageFlow.value = "Xuất sao lưu thất bại: ${err.localizedMessage ?: "lỗi ghi file"}"
            }
        }
    }

    fun restoreBackupFromUri(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch {
            errorMessageFlow.value = null
            val raw = runCatching {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: error("Không thể đọc file sao lưu.")
                }
            }.getOrElse { err ->
                statusMessageFlow.value = null
                errorMessageFlow.value = "Đọc file thất bại: ${err.localizedMessage ?: "lỗi file"}"
                return@launch
            }
            backupManager.restoreFromJson(raw)
                .onSuccess { summary ->
                    statusMessageFlow.value =
                        "Đã khôi phục: ${summary.savedWordsRestored} từ, ${summary.studyLogsRestored} ngày học, ${summary.writingRestored} bài viết, ${summary.mistakesRestored} lỗi."
                }
                .onFailure { err ->
                    statusMessageFlow.value = null
                    errorMessageFlow.value = "File sao lưu không hợp lệ: ${err.localizedMessage ?: "lỗi JSON"}"
                }
        }
    }
}
