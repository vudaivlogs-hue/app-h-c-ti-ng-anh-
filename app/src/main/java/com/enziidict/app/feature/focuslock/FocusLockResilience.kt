package com.enziidict.app.feature.focuslock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.database.FocusLockStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Layer 2 Recovery Helpers:
 * - Immediate AlarmManager wakeup when task is swiped away from Recents
 * - 15-minute WorkManager periodic watchdog
 */
object FocusLockWatchdogScheduler {
    const val ACTION_RESTART_APP_BLOCKER = "com.enziidict.app.action.RESTART_APP_BLOCKER"
    private const val RESTART_ALARM_REQUEST_CODE = 3010
    private const val WATCHDOG_WORK_NAME = "enzii_focus_lock_watchdog"

    fun scheduleImmediateRestartAlarm(context: Context, delayMs: Long = 1_500L) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildRestartPendingIntent(appContext)
        val triggerAtElapsed = SystemClock.elapsedRealtime() + delayMs.coerceAtLeast(1_000L)

        runCatching {
            val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canUseExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsed,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsed,
                    pendingIntent
                )
            }
        }
    }

    fun cancelRestartAlarm(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarmManager.cancel(buildRestartPendingIntent(appContext))
        }
    }

    fun syncWatchdog(context: Context, shouldRun: Boolean) {
        val appContext = context.applicationContext
        runCatching {
            val workManager = WorkManager.getInstance(appContext)
            if (shouldRun) {
                val request = PeriodicWorkRequestBuilder<FocusLockWatchdogWorker>(
                    15L,
                    TimeUnit.MINUTES
                ).build()
                workManager.enqueueUniquePeriodicWork(
                    WATCHDOG_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            } else {
                workManager.cancelUniqueWork(WATCHDOG_WORK_NAME)
            }
        }
    }

    private fun buildRestartPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, FocusLockRestartReceiver::class.java).apply {
            action = ACTION_RESTART_APP_BLOCKER
        }
        return PendingIntent.getBroadcast(
            context,
            RESTART_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

/**
 * Handles BOOT_COMPLETED, app updates, and AlarmManager restart broadcasts
 * after the user swipes Enzii Dict away from Recent Apps.
 */
@AndroidEntryPoint
class FocusLockRestartReceiver : BroadcastReceiver() {

    @Inject
    lateinit var focusLockRepository: FocusLockRepository

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val isSupportedAction = action == FocusLockWatchdogScheduler.ACTION_RESTART_APP_BLOCKER ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        if (!isSupportedAction) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                focusLockRepository.resetEmergencyIfNewDay()
                val eval = focusLockRepository.getCurrentEvaluation()
                val shouldRun = eval.status != FocusLockStatus.DISABLED && eval.lockedPackages.isNotEmpty()
                AppBlockerService.syncServiceState(appContext, shouldRun)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

/**
 * Periodic 15-minute WorkManager watchdog ensuring AppBlockerService stays alive
 * if OEM battery managers ever kill the foreground monitor.
 */
@HiltWorker
class FocusLockWatchdogWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val focusLockRepository: FocusLockRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        focusLockRepository.resetEmergencyIfNewDay()
        val eval = focusLockRepository.getCurrentEvaluation()
        val shouldRun = eval.status != FocusLockStatus.DISABLED && eval.lockedPackages.isNotEmpty()
        AppBlockerService.syncServiceState(applicationContext, shouldRun)
        return Result.success()
    }
}
