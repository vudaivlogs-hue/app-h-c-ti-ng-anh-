package com.enziidict.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.enziidict.app.core.database.AchievementRepository
import com.enziidict.app.core.audio.LocalSoundEffectsEnabled
import com.enziidict.app.core.database.DictionaryPackUpgrader
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.database.FocusLockStatus
import com.enziidict.app.core.database.LearningProgressRepository
import com.enziidict.app.core.database.VocabPackSeeder
import com.enziidict.app.core.model.ExamLaunchConfig
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.model.SpeakingTopic
import com.enziidict.app.core.network.AppThemeMode
import com.enziidict.app.core.network.AppUpdateManager
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.core.network.UpdateCheckOutcome
import com.enziidict.app.core.network.UserSettings
import com.enziidict.app.core.notification.EnziiNotificationHelper
import com.enziidict.app.data.local.dao.SavedWordDao
import com.enziidict.app.feature.audio.HandsFreeScreen
import com.enziidict.app.feature.dictionary.DictionaryScreen
import com.enziidict.app.feature.exam.ExamHubScreen
import com.enziidict.app.feature.exam.ExamRunnerScreen
import com.enziidict.app.feature.focuslock.AppBlockerService
import com.enziidict.app.feature.focuslock.FocusLockScreen
import com.enziidict.app.feature.grammar.GrammarScreen
import com.enziidict.app.feature.home.HomeScreen
import com.enziidict.app.feature.listening.ListeningScreen
import com.enziidict.app.feature.mistakes.MistakesScreen
import com.enziidict.app.widget.EnziiWordWidgetProvider
import com.enziidict.app.feature.onboarding.OnboardingScreen
import com.enziidict.app.feature.progress.AchievementCelebrationDialog
import com.enziidict.app.feature.progress.LearningSummaryScreen
import com.enziidict.app.feature.reading.ReadingScreen
import com.enziidict.app.feature.settings.SettingsScreen
import com.enziidict.app.feature.shadowing.ShadowingItem
import com.enziidict.app.feature.shadowing.ShadowingPresets
import com.enziidict.app.feature.shadowing.ShadowingScreen
import com.enziidict.app.feature.speaking.SpeakingScreen
import com.enziidict.app.feature.srs.FlashcardScreen
import com.enziidict.app.feature.translate.TranslateScreen
import com.enziidict.app.feature.writing.WritingScreen
import com.enziidict.app.ui.components.EnziiSplashOverlay
import com.enziidict.app.ui.components.LocalMascotAnimationEnabled
import com.enziidict.app.ui.components.LocalMascotVisualStyle
import com.enziidict.app.ui.theme.EnziiDictTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Trang chủ", Icons.Default.Home),
    DICTIONARY("Từ điển", Icons.Default.Search),
    SRS("Sổ tay", Icons.Default.Book),
    TRANSLATE("Dịch", Icons.Default.Translate),
    SPEAKING("Nói AI", Icons.Default.Mic)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    @Inject
    lateinit var appUpdateManager: AppUpdateManager

    @Inject
    lateinit var dictionaryPackUpgrader: DictionaryPackUpgrader

    @Inject
    lateinit var vocabPackSeeder: VocabPackSeeder

    @Inject
    lateinit var focusLockRepository: FocusLockRepository

    @Inject
    lateinit var savedWordDao: SavedWordDao

    @Inject
    lateinit var learningProgressRepository: LearningProgressRepository

    @Inject
    lateinit var achievementRepository: AchievementRepository

    private val pendingNotificationIntent = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        pendingNotificationIntent.value = intent

        setContent {
            val settings by settingsDataStore.settingsFlow.collectAsStateWithLifecycle(
                initialValue = UserSettings()
            )
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            DisposableEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
                onDispose {}
            }
            val scope = rememberCoroutineScope()
            var hasAppUpdate by rememberSaveable { mutableStateOf(false) }
            var showOnboardingScreen by rememberSaveable { mutableStateOf(false) }
            var isReconfiguringOnboarding by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                launch {
                    val persisted = settingsDataStore.settingsFlow.first()
                    if (!persisted.onboardingCompleted) {
                        val learnedWordsCount = runCatching {
                            savedWordDao.observeLearnedCount().first()
                        }.getOrDefault(0)
                        if (learnedWordsCount > 0) {
                            // Existing user upgrading to this version: do not block with onboarding
                            settingsDataStore.markOnboardingCompleted()
                        } else {
                            isReconfiguringOnboarding = false
                            showOnboardingScreen = true
                        }
                    }
                }
                launch {
                    dictionaryPackUpgrader.upgradeIfNeeded()
                    vocabPackSeeder.seedCoreIfNeeded()
                    EnziiWordWidgetProvider.requestUpdate(this@MainActivity)
                }
                launch {
                    focusLockRepository.resetEmergencyIfNewDay()
                    val eval = focusLockRepository.getCurrentEvaluation()
                    AppBlockerService.syncServiceState(
                        context = this@MainActivity,
                        shouldRun = eval.status != FocusLockStatus.DISABLED && eval.lockedPackages.isNotEmpty()
                    )
                }
                launch {
                    combine(
                        learningProgressRepository.observeTodayLog(),
                        learningProgressRepository.observeStreakState(),
                        savedWordDao.observeLearnedCount(),
                        focusLockRepository.observeEvaluation()
                    ) { todayLog, streakState, learnedCount, focusEval ->
                        listOf(
                            todayLog?.xpEarned ?: 0,
                            todayLog?.wordsReviewed ?: 0,
                            streakState.currentStreak,
                            learnedCount,
                            focusEval.status.name
                        )
                    }
                        .distinctUntilChanged()
                        .collect {
                            achievementRepository.evaluateAndUnlockMilestones()
                        }
                }
                hasAppUpdate = runCatching {
                    appUpdateManager.checkLatestReleaseIfDue() is UpdateCheckOutcome.UpdateAvailable
                }.getOrDefault(false)
            }

            CompositionLocalProvider(
                LocalMascotAnimationEnabled provides settings.mascotAnimationsEnabled,
                LocalMascotVisualStyle provides settings.mascotVisualStyle,
                LocalSoundEffectsEnabled provides settings.soundEffectsEnabled
            ) {
                EnziiDictTheme(darkTheme = isDark) {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
                var showSettingsScreen by rememberSaveable { mutableStateOf(false) }
                var showFocusLockScreen by rememberSaveable { mutableStateOf(false) }
                var showReadingScreen by rememberSaveable { mutableStateOf(false) }
                var showListeningScreen by rememberSaveable { mutableStateOf(false) }
                var showWritingScreen by rememberSaveable { mutableStateOf(false) }
                var showGrammarScreen by rememberSaveable { mutableStateOf(false) }
                var showShadowingScreen by rememberSaveable { mutableStateOf(false) }
                var showMistakesScreen by rememberSaveable { mutableStateOf(false) }
                var showHandsFreeScreen by rememberSaveable { mutableStateOf(false) }
                var showLearningSummaryScreen by rememberSaveable { mutableStateOf(false) }
                var showExamHubScreen by rememberSaveable { mutableStateOf(false) }
                var initialExamTrack by remember { mutableStateOf<ExamTrack?>(null) }
                var initialExamSkill by remember { mutableStateOf<ExamSkill?>(null) }
                var activeExamLaunchConfig by remember { mutableStateOf<ExamLaunchConfig?>(null) }
                var pendingShadowingItem by remember { mutableStateOf<ShadowingItem?>(null) }
                var pendingSpeakingTopic by remember { mutableStateOf<SpeakingTopic?>(null) }
                var pendingDictionaryQuery by remember { mutableStateOf<String?>(null) }
                var autoStartSrsDueReview by rememberSaveable { mutableStateOf(false) }

                val pendingCelebration by achievementRepository.observePendingCelebration()
                    .collectAsStateWithLifecycle(initialValue = null)

                if (!showSplash && !showOnboardingScreen) {
                    pendingCelebration?.let { celebration ->
                        AchievementCelebrationDialog(
                            celebration = celebration,
                            onDismiss = {
                                scope.launch {
                                    achievementRepository.markCelebrationSeen(celebration.definition.id)
                                }
                            }
                        )
                    }
                }

                val incomingIntent by pendingNotificationIntent.collectAsStateWithLifecycle()
                LaunchedEffect(incomingIntent) {
                    val dest = incomingIntent?.getStringExtra(EnziiNotificationHelper.EXTRA_DEST)
                    if (!dest.isNullOrBlank()) {
                        showSplash = false
                        showSettingsScreen = false
                        showFocusLockScreen = false
                        showReadingScreen = false
                        showListeningScreen = false
                        showWritingScreen = false
                        showGrammarScreen = false
                        showMistakesScreen = false
                        showHandsFreeScreen = false
                        showLearningSummaryScreen = false
                        showExamHubScreen = false
                        activeExamLaunchConfig = null
                        when (dest) {
                            EnziiNotificationHelper.DEST_SRS -> {
                                showShadowingScreen = false
                                currentTab = MainTab.SRS
                            }
                            EnziiNotificationHelper.DEST_DICTIONARY_WORD -> {
                                showShadowingScreen = false
                                pendingDictionaryQuery = incomingIntent
                                    ?.getStringExtra(EnziiNotificationHelper.EXTRA_WORD)
                                    ?.takeIf { it.isNotBlank() }
                                currentTab = MainTab.DICTIONARY
                            }
                            EnziiNotificationHelper.DEST_SHADOWING -> {
                                val sid = incomingIntent?.getStringExtra(EnziiNotificationHelper.EXTRA_SHADOWING_ID)
                                pendingShadowingItem = ShadowingPresets.ALL.firstOrNull { it.id == sid }
                                showShadowingScreen = true
                            }
                            EnziiNotificationHelper.DEST_HANDS_FREE -> {
                                showShadowingScreen = false
                                showHandsFreeScreen = true
                            }
                        }
                        pendingNotificationIntent.value = null
                    }
                }

                val hasOverlayRoute = showOnboardingScreen ||
                    showFocusLockScreen ||
                    showSettingsScreen ||
                    showLearningSummaryScreen ||
                    activeExamLaunchConfig != null ||
                    showExamHubScreen ||
                    showShadowingScreen ||
                    showMistakesScreen ||
                    showHandsFreeScreen ||
                    showListeningScreen ||
                    showWritingScreen ||
                    showGrammarScreen ||
                    showReadingScreen

                BackHandler(enabled = !showSplash && (hasOverlayRoute || currentTab != MainTab.HOME)) {
                    when {
                        showOnboardingScreen && isReconfiguringOnboarding -> {
                            showOnboardingScreen = false
                            isReconfiguringOnboarding = false
                        }
                        showFocusLockScreen -> showFocusLockScreen = false
                        showSettingsScreen -> showSettingsScreen = false
                        showLearningSummaryScreen -> showLearningSummaryScreen = false
                        activeExamLaunchConfig != null -> activeExamLaunchConfig = null
                        showExamHubScreen -> showExamHubScreen = false
                        showShadowingScreen -> showShadowingScreen = false
                        showMistakesScreen -> showMistakesScreen = false
                        showHandsFreeScreen -> showHandsFreeScreen = false
                        showListeningScreen -> showListeningScreen = false
                        showWritingScreen -> showWritingScreen = false
                        showGrammarScreen -> showGrammarScreen = false
                        showReadingScreen -> showReadingScreen = false
                        currentTab != MainTab.HOME -> currentTab = MainTab.HOME
                    }
                }

                val topRouteKey = when {
                    showSplash -> "splash"
                    showOnboardingScreen -> "onboarding"
                    showFocusLockScreen -> "focus_lock"
                    showSettingsScreen -> "settings"
                    showLearningSummaryScreen -> "summary"
                    activeExamLaunchConfig != null -> "exam_runner"
                    showExamHubScreen -> "exam_hub"
                    showShadowingScreen -> "shadowing"
                    showMistakesScreen -> "mistakes"
                    showHandsFreeScreen -> "hands_free"
                    showListeningScreen -> "listening"
                    showWritingScreen -> "writing"
                    showGrammarScreen -> "grammar"
                    showReadingScreen -> "reading"
                    else -> "main"
                }

                AnimatedContent(
                    targetState = topRouteKey,
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(
                            initialScale = 0.985f,
                            animationSpec = tween(180)
                        )).togetherWith(fadeOut(tween(120)))
                    },
                    label = "top_route_transition"
                ) { route ->
                when (route) {
                    "splash" -> {
                        EnziiSplashOverlay(onFinished = { showSplash = false })
                    }
                    "onboarding" -> {
                        OnboardingScreen(
                            isReconfiguring = isReconfiguringOnboarding,
                            onCompleted = { openFocusLock ->
                                showOnboardingScreen = false
                                isReconfiguringOnboarding = false
                                if (openFocusLock) {
                                    showFocusLockScreen = true
                                }
                            },
                            onCancel = {
                                showOnboardingScreen = false
                                isReconfiguringOnboarding = false
                            }
                        )
                    }
                    "focus_lock" -> {
                        FocusLockScreen(onBack = { showFocusLockScreen = false })
                    }
                    "settings" -> {
                        SettingsScreen(
                            onBack = { showSettingsScreen = false },
                            onOpenFocusLock = {
                                showSettingsScreen = false
                                showFocusLockScreen = true
                            },
                            onOpenGoalSetup = {
                                showSettingsScreen = false
                                isReconfiguringOnboarding = true
                                showOnboardingScreen = true
                            }
                        )
                    }
                    "summary" -> {
                        LearningSummaryScreen(onBack = { showLearningSummaryScreen = false })
                    }
                    "exam_runner" -> {
                        activeExamLaunchConfig?.let { launchCfg ->
                            ExamRunnerScreen(
                                config = launchCfg,
                                onExit = { activeExamLaunchConfig = null }
                            )
                        }
                    }
                    "exam_hub" -> {
                        ExamHubScreen(
                            initialTrack = initialExamTrack,
                            initialSkill = initialExamSkill,
                            onInitialTrackConsumed = {
                                initialExamTrack = null
                                initialExamSkill = null
                            },
                            onStartExam = { launchCfg -> activeExamLaunchConfig = launchCfg },
                            onBack = { showExamHubScreen = false }
                        )
                    }
                    "shadowing" -> {
                        ShadowingScreen(
                            initialItem = pendingShadowingItem,
                            onInitialItemConsumed = { pendingShadowingItem = null },
                            onBack = { showShadowingScreen = false }
                        )
                    }
                    "listening" -> {
                        ListeningScreen(
                            onBack = { showListeningScreen = false }
                        )
                    }
                    "mistakes" -> {
                        MistakesScreen(
                            onBack = { showMistakesScreen = false }
                        )
                    }
                    "hands_free" -> {
                        HandsFreeScreen(
                            onBack = { showHandsFreeScreen = false }
                        )
                    }
                    "writing" -> {
                        WritingScreen(
                            onBack = { showWritingScreen = false },
                            onOpenSettings = {
                                showWritingScreen = false
                                showSettingsScreen = true
                            }
                        )
                    }
                    "grammar" -> {
                        GrammarScreen(
                            onBack = { showGrammarScreen = false },
                            onOpenSettings = {
                                showGrammarScreen = false
                                showSettingsScreen = true
                            }
                        )
                    }
                    "reading" -> {
                        Scaffold(containerColor = MaterialTheme.colorScheme.background) { pad ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(pad)
                            ) {
                                ReadingScreen(
                                    onBackToHome = { showReadingScreen = false },
                                    onOpenShadowing = { item ->
                                        pendingShadowingItem = item
                                        showShadowingScreen = true
                                    }
                                )
                            }
                        }
                    }
                    else -> {
                        EnziiMainScaffold(
                            currentTab = currentTab,
                            isDark = isDark,
                            hasAppUpdate = hasAppUpdate,
                            onSelectTab = { currentTab = it },
                            onOpenSummary = { showLearningSummaryScreen = true },
                            onOpenReading = { showReadingScreen = true },
                            onToggleTheme = {
                                scope.launch {
                                    val next = if (isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                    settingsDataStore.saveThemeMode(next)
                                }
                            },
                            onOpenSettings = { showSettingsScreen = true }
                        ) { paddingModifier ->
                            AnimatedContent(
                                targetState = currentTab,
                                modifier = paddingModifier,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220)))
                                        .togetherWith(fadeOut(tween(150)))
                                },
                                label = "main_tab_transition"
                            ) { tab ->
                                when (tab) {
                                    MainTab.HOME -> HomeScreen(
                                        onOpenSrs = {
                                            autoStartSrsDueReview = false
                                            currentTab = MainTab.SRS
                                        },
                                        onOpenReading = { showReadingScreen = true },
                                        onOpenTranslate = { currentTab = MainTab.TRANSLATE },
                                        onOpenListening = { showListeningScreen = true },
                                        onOpenWriting = { showWritingScreen = true },
                                        onOpenGrammar = { showGrammarScreen = true },
                                        onOpenShadowing = {
                                            pendingShadowingItem = null
                                            showShadowingScreen = true
                                        },
                                        onOpenMistakes = { showMistakesScreen = true },
                                        onOpenHandsFree = { showHandsFreeScreen = true },
                                        onOpenExamHub = { preferredTrack, preferredSkill ->
                                            initialExamTrack = preferredTrack
                                            initialExamSkill = preferredSkill
                                            showExamHubScreen = true
                                        },
                                        onOpenFocusLock = { showFocusLockScreen = true },
                                        onOpenLearningSummary = { showLearningSummaryScreen = true },
                                        onOpenSettings = { showSettingsScreen = true },
                                        hasAppUpdate = hasAppUpdate
                                    )
                                    MainTab.DICTIONARY -> DictionaryScreen(
                                        initialQuery = pendingDictionaryQuery,
                                        onInitialQueryConsumed = { pendingDictionaryQuery = null },
                                        onOpenShadowing = { item ->
                                            pendingShadowingItem = item
                                            showShadowingScreen = true
                                        }
                                    )
                                    MainTab.SRS -> FlashcardScreen(
                                        autoStartDueReview = autoStartSrsDueReview,
                                        onAutoStartDueReviewConsumed = { autoStartSrsDueReview = false },
                                        onOpenLearningSummary = { showLearningSummaryScreen = true }
                                    )
                                    MainTab.TRANSLATE -> TranslateScreen(
                                        onOpenSettings = { showSettingsScreen = true }
                                    )
                                    MainTab.SPEAKING -> SpeakingScreen(
                                        initialTopic = pendingSpeakingTopic,
                                        onInitialTopicConsumed = { pendingSpeakingTopic = null },
                                        onOpenSettings = { showSettingsScreen = true }
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNotificationIntent.value = intent
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnziiMainScaffold(
    currentTab: MainTab,
    isDark: Boolean,
    hasAppUpdate: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onOpenSummary: () -> Unit,
    onOpenReading: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (currentTab != MainTab.HOME) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Enzii Dict",
                            fontWeight = FontWeight.ExtraBold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    actions = {
                        IconButton(onClick = onOpenSummary) {
                            Icon(Icons.Default.Insights, contentDescription = "Tổng kết học tập")
                        }
                        IconButton(onClick = onOpenReading) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Đọc song ngữ")
                        }
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Đổi giao diện Sáng/Tối"
                            )
                        }
                        IconButton(onClick = onOpenSettings) {
                            BadgedBox(
                                badge = {
                                    if (hasAppUpdate) {
                                        Badge()
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Cài đặt")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        content(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}
