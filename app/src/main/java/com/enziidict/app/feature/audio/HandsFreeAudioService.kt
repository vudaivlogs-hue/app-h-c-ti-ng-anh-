package com.enziidict.app.feature.audio

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.enziidict.app.MainActivity
import com.enziidict.app.R
import com.enziidict.app.core.audio.TtsAccent
import com.enziidict.app.core.audio.TtsManager
import com.enziidict.app.core.notification.EnziiNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume

@AndroidEntryPoint
class HandsFreeAudioService : Service() {

    @Inject
    lateinit var controller: HandsFreePlaybackController

    @Inject
    lateinit var ttsManager: TtsManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playbackJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        EnziiNotificationHelper.ensureChannels(this)
        when (intent?.action) {
            ACTION_PLAY, ACTION_RESUME -> {
                controller.updateInternalState { it.copy(isPlaying = true, isPaused = false) }
                startInForeground()
                restartLoopFromCurrent()
            }
            ACTION_PAUSE -> {
                playbackJob?.cancel()
                ttsManager.stop()
                controller.updateInternalState { it.copy(isPaused = true, currentStep = HandsFreeStep.IDLE) }
                updateNotification()
            }
            ACTION_NEXT -> {
                val state = controller.state.value
                if (state.queue.isNotEmpty()) {
                    val nextIdx = (state.currentIndex + 1) % state.queue.size
                    controller.updateInternalState { it.copy(currentIndex = nextIdx, isPaused = false, isPlaying = true) }
                    startInForeground()
                    restartLoopFromCurrent()
                }
            }
            ACTION_PREV -> {
                val state = controller.state.value
                if (state.queue.isNotEmpty()) {
                    val prevIdx = if (state.currentIndex - 1 < 0) state.queue.lastIndex else state.currentIndex - 1
                    controller.updateInternalState { it.copy(currentIndex = prevIdx, isPaused = false, isPlaying = true) }
                    startInForeground()
                    restartLoopFromCurrent()
                }
            }
            ACTION_STOP -> {
                stopAndShutdown()
            }
        }
        return START_NOT_STICKY
    }

    private fun startInForeground() {
        val notification = buildNotification()
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            EnziiNotificationHelper.NOTIF_ID_HANDS_FREE_AUDIO,
            notification,
            fgsType
        )
    }

    private fun updateNotification() {
        val manager = getSystemService(android.app.NotificationManager::class.java) ?: return
        manager.notify(EnziiNotificationHelper.NOTIF_ID_HANDS_FREE_AUDIO, buildNotification())
    }

    private fun buildNotification(): Notification {
        val state = controller.state.value
        val item = state.currentItem
        val title = item?.titleEn ?: "Nghe rảnh tay Enzii Dict"
        val text = buildString {
            append(state.currentStep.labelVi)
            if (!item?.meaningVi.isNullOrBlank()) {
                append(" • ")
                append(item?.meaningVi)
            }
        }

        val contentIntent = PendingIntent.getActivity(
            this,
            3001,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EnziiNotificationHelper.EXTRA_DEST, EnziiNotificationHelper.DEST_HANDS_FREE)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = servicePendingIntent(ACTION_PREV, 3002)
        val toggleAction = if (state.isPaused) ACTION_RESUME else ACTION_PAUSE
        val toggleLabel = if (state.isPaused) "Tiếp tục" else "Tạm dừng"
        val toggleIcon = if (state.isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause
        val togglePending = servicePendingIntent(toggleAction, 3003)
        val nextPending = servicePendingIntent(ACTION_NEXT, 3004)
        val stopPending = servicePendingIntent(ACTION_STOP, 3005)

        return NotificationCompat.Builder(this, EnziiNotificationHelper.CHANNEL_HANDS_FREE_AUDIO)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(contentIntent)
            .setOngoing(state.isPlaying && !state.isPaused)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, "Trước", prevPending)
            .addAction(toggleIcon, toggleLabel, togglePending)
            .addAction(android.R.drawable.ic_media_next, "Sau", nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dừng", stopPending)
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, HandsFreeAudioService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun restartLoopFromCurrent() {
        playbackJob?.cancel()
        ttsManager.stop()
        playbackJob = serviceScope.launch {
            while (isActive) {
                val state = controller.state.value
                if (!state.isPlaying || state.isPaused || state.queue.isEmpty()) break
                if (state.sleepEndsAtMillis > 0L && System.currentTimeMillis() >= state.sleepEndsAtMillis) {
                    stopAndShutdown()
                    break
                }

                val item = state.queue.getOrNull(state.currentIndex) ?: break
                val config = state.config
                val repeats = config.repeatEach.coerceIn(1, 3)

                for (r in 0 until repeats) {
                    if (!isActive || controller.state.value.isPaused) break
                    controller.updateInternalState { it.copy(currentStep = HandsFreeStep.SPEAKING_EN) }
                    updateNotification()
                    speakEnglishSuspend(item.titleEn, config.speechRate)

                    if (config.pauseSeconds > 0f && isActive && !controller.state.value.isPaused) {
                        controller.updateInternalState { it.copy(currentStep = HandsFreeStep.PAUSING) }
                        updateNotification()
                        delay((config.pauseSeconds * 1000f).toLong())
                    }
                }

                if (config.speakVietnamese && item.meaningVi.isNotBlank() && isActive && !controller.state.value.isPaused) {
                    controller.updateInternalState { it.copy(currentStep = HandsFreeStep.SPEAKING_VI) }
                    updateNotification()
                    speakVietnameseSuspend(item.meaningVi, 0.98f)
                    delay(500L)
                }

                if (config.speakExample && item.exampleEn.isNotBlank() && isActive && !controller.state.value.isPaused) {
                    controller.updateInternalState { it.copy(currentStep = HandsFreeStep.SPEAKING_EXAMPLE) }
                    updateNotification()
                    speakEnglishSuspend(item.exampleEn, config.speechRate)
                    delay(700L)
                }

                if (!isActive || controller.state.value.isPaused) break

                val latest = controller.state.value
                val nextIdx = latest.currentIndex + 1
                if (nextIdx < latest.queue.size) {
                    controller.updateInternalState { it.copy(currentIndex = nextIdx) }
                } else if (latest.config.loopPlaylist && latest.queue.isNotEmpty()) {
                    controller.updateInternalState { it.copy(currentIndex = 0) }
                } else {
                    stopAndShutdown()
                    break
                }
            }
        }
    }

    private suspend fun speakEnglishSuspend(text: String, rate: Float) {
        suspendCancellableCoroutine<Unit> { cont ->
            ttsManager.speak(
                text = text,
                accent = TtsAccent.US,
                speechRate = rate,
                onDone = { if (cont.isActive) cont.resume(Unit) },
                onError = { if (cont.isActive) cont.resume(Unit) }
            )
            cont.invokeOnCancellation { ttsManager.stop() }
        }
    }

    private suspend fun speakVietnameseSuspend(text: String, rate: Float) {
        suspendCancellableCoroutine<Unit> { cont ->
            ttsManager.speakWithLocale(
                text = text,
                locale = Locale("vi", "VN"),
                speechRate = rate,
                onDone = { if (cont.isActive) cont.resume(Unit) },
                onError = { if (cont.isActive) cont.resume(Unit) }
            )
            cont.invokeOnCancellation { ttsManager.stop() }
        }
    }

    private fun stopAndShutdown() {
        playbackJob?.cancel()
        ttsManager.stop()
        controller.updateInternalState {
            it.copy(
                isPlaying = false,
                isPaused = false,
                currentStep = HandsFreeStep.IDLE,
                sleepEndsAtMillis = 0L
            )
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        playbackJob?.cancel()
        ttsManager.stop()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.enziidict.app.audio.ACTION_PLAY"
        const val ACTION_PAUSE = "com.enziidict.app.audio.ACTION_PAUSE"
        const val ACTION_RESUME = "com.enziidict.app.audio.ACTION_RESUME"
        const val ACTION_NEXT = "com.enziidict.app.audio.ACTION_NEXT"
        const val ACTION_PREV = "com.enziidict.app.audio.ACTION_PREV"
        const val ACTION_STOP = "com.enziidict.app.audio.ACTION_STOP"
    }
}
