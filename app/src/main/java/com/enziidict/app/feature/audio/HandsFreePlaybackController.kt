package com.enziidict.app.feature.audio

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HandsFreePlaybackController @Inject constructor() {
    private val _state = MutableStateFlow(HandsFreePlaybackState())
    val state: StateFlow<HandsFreePlaybackState> = _state.asStateFlow()

    fun setQueue(items: List<HandsFreeQueueItem>, resetIndex: Boolean = true) {
        _state.update { current ->
            val nextIdx = if (resetIndex) 0 else current.currentIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
            current.copy(
                queue = items,
                currentIndex = nextIdx,
                statusNote = if (items.isEmpty()) "Chưa có nội dung trong nguồn này." else null
            )
        }
    }

    fun updateConfig(transform: (HandsFreeConfig) -> HandsFreeConfig) {
        _state.update { current ->
            val nextConfig = transform(current.config)
            val sleepEnd = if (nextConfig.sleepTimerMinutes > 0 && current.isPlaying) {
                System.currentTimeMillis() + nextConfig.sleepTimerMinutes * 60_000L
            } else if (nextConfig.sleepTimerMinutes == 0) {
                0L
            } else {
                current.sleepEndsAtMillis
            }
            current.copy(config = nextConfig, sleepEndsAtMillis = sleepEnd)
        }
    }

    fun startPlayback(context: Context, startIndex: Int? = null) {
        val current = _state.value
        if (current.queue.isEmpty()) {
            _state.update { it.copy(statusNote = "Danh sách nghe đang trống.") }
            return
        }
        val targetIndex = (startIndex ?: current.currentIndex).coerceIn(0, current.queue.lastIndex)
        val sleepEnd = if (current.config.sleepTimerMinutes > 0) {
            System.currentTimeMillis() + current.config.sleepTimerMinutes * 60_000L
        } else {
            0L
        }
        _state.update {
            it.copy(
                currentIndex = targetIndex,
                isPlaying = true,
                isPaused = false,
                sleepEndsAtMillis = sleepEnd,
                statusNote = null
            )
        }
        sendServiceAction(context, HandsFreeAudioService.ACTION_PLAY)
    }

    fun togglePlayPause(context: Context) {
        val current = _state.value
        if (!current.isPlaying) {
            startPlayback(context)
        } else if (current.isPaused) {
            _state.update { it.copy(isPaused = false) }
            sendServiceAction(context, HandsFreeAudioService.ACTION_RESUME)
        } else {
            _state.update { it.copy(isPaused = true, currentStep = HandsFreeStep.IDLE) }
            sendServiceAction(context, HandsFreeAudioService.ACTION_PAUSE)
        }
    }

    fun skipNext(context: Context) {
        if (_state.value.queue.isEmpty()) return
        sendServiceAction(context, HandsFreeAudioService.ACTION_NEXT)
    }

    fun skipPrevious(context: Context) {
        if (_state.value.queue.isEmpty()) return
        sendServiceAction(context, HandsFreeAudioService.ACTION_PREV)
    }

    fun stop(context: Context) {
        _state.update {
            it.copy(
                isPlaying = false,
                isPaused = false,
                currentStep = HandsFreeStep.IDLE,
                sleepEndsAtMillis = 0L
            )
        }
        sendServiceAction(context, HandsFreeAudioService.ACTION_STOP)
    }

    internal fun updateInternalState(transform: (HandsFreePlaybackState) -> HandsFreePlaybackState) {
        _state.update(transform)
    }

    private fun sendServiceAction(context: Context, action: String) {
        val intent = Intent(context.applicationContext, HandsFreeAudioService::class.java).apply {
            this.action = action
        }
        if (action == HandsFreeAudioService.ACTION_PLAY || action == HandsFreeAudioService.ACTION_RESUME) {
            ContextCompat.startForegroundService(context.applicationContext, intent)
        } else {
            runCatching { context.applicationContext.startService(intent) }
        }
    }
}
