package com.enziidict.app.feature.focuslock

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.enziidict.app.core.database.FocusLockPolicyEvaluator
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.database.FocusLockStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject

/**
 * Layer 1 (Core): AccessibilityService bound directly by system_server.
 * Detects foreground window changes with near-zero latency and survives
 * when the user swipes Enzii Dict away from Recent Apps.
 */
@AndroidEntryPoint
class EnziiAppLockAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var focusLockRepository: FocusLockRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var cacheJob: Job? = null

    @Volatile
    private var lockedLabelsByPkg: Map<String, String> = emptyMap()
    private val hasLoadedLockedApps = AtomicBoolean(false)
    private val lastBlockLaunchAtMillis = AtomicLong(0L)
    private var lastObservedDate: LocalDate = LocalDate.now()

    override fun onServiceConnected() {
        super.onServiceConnected()
        isRunning.set(true)

        cacheJob?.cancel()
        cacheJob = serviceScope.launch {
            focusLockRepository.observeLockedApps().collect { list ->
                lockedLabelsByPkg = list.associate { it.packageName to it.appLabel }
                hasLoadedLockedApps.set(true)
            }
        }

        serviceScope.launch {
            val eval = focusLockRepository.getCurrentEvaluation()
            val shouldRun = eval.status != FocusLockStatus.DISABLED && eval.lockedPackages.isNotEmpty()
            FocusLockWatchdogScheduler.syncWatchdog(applicationContext, shouldRun)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString()?.trim().orEmpty()
        if (FocusLockPolicyEvaluator.isProtectedSystemPackage(pkg, packageName)) return

        // Fast-path skip to avoid DB queries on launcher/allowed apps once cache is warm.
        if (hasLoadedLockedApps.get() && pkg !in lockedLabelsByPkg) return

        serviceScope.launch {
            val now = System.currentTimeMillis()
            val today = LocalDate.now()
            if (today != lastObservedDate) {
                lastObservedDate = today
                focusLockRepository.resetEmergencyIfNewDay(today)
            }

            val eval = focusLockRepository.getCurrentEvaluation(nowMillis = now, today = today)
            if (!FocusLockPolicyEvaluator.shouldBlockPackage(pkg, eval, packageName)) {
                return@launch
            }

            val prevAt = lastBlockLaunchAtMillis.get()
            if (now - prevAt < BLOCK_COOLDOWN_MS) return@launch
            if (!lastBlockLaunchAtMillis.compareAndSet(prevAt, now)) return@launch

            val blockedLabel = lockedLabelsByPkg[pkg] ?: pkg
            withContext(Dispatchers.Main) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                launchBlockedScreen(blockedPackage = pkg, blockedLabel = blockedLabel)
            }
        }
    }

    override fun onInterrupt() {
        // No audio/speech feedback owned by this AccessibilityService.
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isRunning.set(false)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        isRunning.set(false)
        cacheJob?.cancel()
        cacheJob = null
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun launchBlockedScreen(blockedPackage: String, blockedLabel: String) {
        val intent = Intent(this, BlockedAppActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(BlockedAppActivity.EXTRA_BLOCKED_PACKAGE, blockedPackage)
            putExtra(BlockedAppActivity.EXTRA_BLOCKED_LABEL, blockedLabel)
        }
        runCatching { startActivity(intent) }
    }

    companion object {
        private const val BLOCK_COOLDOWN_MS = 1_200L
        val isRunning = AtomicBoolean(false)
    }
}
