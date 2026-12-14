package com.enziidict.app.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class SoundEffectKind {
    CORRECT,
    WRONG,
    FLIP,
    COMPLETE
}

/**
 * Pure Kotlin 16-bit PCM tone synthesizer for soft, pleasant micro-SFX chimes
 * without shipping binary audio assets.
 */
object EnziiToneSynthesizer {
    const val SAMPLE_RATE_HZ: Int = 22_050

    private val cachedBuffers: Map<SoundEffectKind, ShortArray> by lazy {
        SoundEffectKind.entries.associateWith { kind -> generateBuffer(kind) }
    }

    fun bufferFor(kind: SoundEffectKind): ShortArray {
        return cachedBuffers.getValue(kind)
    }

    fun generateBuffer(kind: SoundEffectKind): ShortArray = when (kind) {
        SoundEffectKind.CORRECT -> synthesizeChime(
            frequenciesHz = floatArrayOf(523.25f, 659.25f, 783.99f),
            noteDurationMs = 70,
            gapMs = 16,
            amplitude = 0.22f
        )
        SoundEffectKind.WRONG -> synthesizeChime(
            frequenciesHz = floatArrayOf(311.13f, 261.63f),
            noteDurationMs = 90,
            gapMs = 20,
            amplitude = 0.18f
        )
        SoundEffectKind.FLIP -> synthesizeChime(
            frequenciesHz = floatArrayOf(740f),
            noteDurationMs = 32,
            gapMs = 0,
            amplitude = 0.12f
        )
        SoundEffectKind.COMPLETE -> synthesizeChime(
            frequenciesHz = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f),
            noteDurationMs = 85,
            gapMs = 16,
            amplitude = 0.24f
        )
    }

    fun synthesizeChime(
        frequenciesHz: FloatArray,
        noteDurationMs: Int,
        gapMs: Int,
        amplitude: Float
    ): ShortArray {
        if (frequenciesHz.isEmpty() || noteDurationMs <= 0) return ShortArray(0)
        val noteSamples = (SAMPLE_RATE_HZ * noteDurationMs / 1000.0).roundToInt().coerceAtLeast(1)
        val gapSamples = (SAMPLE_RATE_HZ * gapMs.coerceAtLeast(0) / 1000.0).roundToInt()
        val totalSamples = frequenciesHz.size * noteSamples + (frequenciesHz.size - 1).coerceAtLeast(0) * gapSamples
        val output = ShortArray(totalSamples)
        val attackSamples = (SAMPLE_RATE_HZ * 0.010f).roundToInt().coerceAtLeast(1).coerceAtMost(noteSamples)
        val clampedAmp = amplitude.coerceIn(0f, 0.9f)

        var cursor = 0
        frequenciesHz.forEachIndexed { idx, freq ->
            for (i in 0 until noteSamples) {
                val attack = if (i < attackSamples) i.toFloat() / attackSamples else 1f
                val progress = i.toFloat() / noteSamples.toFloat()
                val decay = exp(-4.2 * progress).toFloat()
                val sample = sin(2.0 * PI * freq * i / SAMPLE_RATE_HZ).toFloat() * attack * decay * clampedAmp
                output[cursor + i] = (sample * Short.MAX_VALUE)
                    .roundToInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            cursor += noteSamples
            if (idx < frequenciesHz.lastIndex) {
                cursor += gapSamples
            }
        }
        return output
    }
}

object EnziiSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun play(kind: SoundEffectKind) {
        scope.launch {
            playSynchronously(kind)
        }
    }

    private suspend fun playSynchronously(kind: SoundEffectKind) {
        val samples = EnziiToneSynthesizer.bufferFor(kind)
        if (samples.isEmpty()) return
        var track: AudioTrack? = null
        val durationMs = ((samples.size * 1000L) / EnziiToneSynthesizer.SAMPLE_RATE_HZ) + 40L
        val started = runCatching {
            val byteSize = samples.size * 2
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(EnziiToneSynthesizer.SAMPLE_RATE_HZ)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteSize)
                .build()
            track = audioTrack
            audioTrack.write(samples, 0, samples.size)
            audioTrack.play()
            true
        }.getOrDefault(false)

        if (started) {
            delay(durationMs)
        }
        runCatching {
            track?.stop()
        }
        runCatching {
            track?.release()
        }
    }
}

val LocalSoundEffectsEnabled = staticCompositionLocalOf { true }

@Immutable
class EnziiSoundEffectsController(
    private val enabled: Boolean,
    private val player: (SoundEffectKind) -> Unit = EnziiSoundPlayer::play
) {
    fun playCorrect() {
        if (enabled) player(SoundEffectKind.CORRECT)
    }

    fun playWrong() {
        if (enabled) player(SoundEffectKind.WRONG)
    }

    fun playFlip() {
        if (enabled) player(SoundEffectKind.FLIP)
    }

    fun playComplete() {
        if (enabled) player(SoundEffectKind.COMPLETE)
    }
}

@Composable
fun rememberEnziiSoundEffects(): EnziiSoundEffectsController {
    val enabled = LocalSoundEffectsEnabled.current
    return remember(enabled) { EnziiSoundEffectsController(enabled) }
}
