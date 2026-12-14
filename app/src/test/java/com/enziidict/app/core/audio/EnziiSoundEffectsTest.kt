package com.enziidict.app.core.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class EnziiSoundEffectsTest {

    @Test
    fun toneSynthesizer_generatesValidNonEmptyClampedBuffersForAllKinds() {
        SoundEffectKind.entries.forEach { kind ->
            val samples = EnziiToneSynthesizer.bufferFor(kind)
            assertTrue("Buffer for $kind should not be empty", samples.isNotEmpty())
            val peak = samples.maxOf { abs(it.toInt()) }
            assertTrue("Buffer for $kind should have audible non-zero peak, actual=$peak", peak in 500..Short.MAX_VALUE)
        }
    }

    @Test
    fun soundEffectsController_dispatchesOnlyWhenEnabled() {
        val played = mutableListOf<SoundEffectKind>()
        val enabledController = EnziiSoundEffectsController(enabled = true) { played.add(it) }
        enabledController.playCorrect()
        enabledController.playWrong()
        enabledController.playFlip()
        enabledController.playComplete()
        assertEquals(
            listOf(
                SoundEffectKind.CORRECT,
                SoundEffectKind.WRONG,
                SoundEffectKind.FLIP,
                SoundEffectKind.COMPLETE
            ),
            played
        )

        played.clear()
        val mutedController = EnziiSoundEffectsController(enabled = false) { played.add(it) }
        mutedController.playCorrect()
        mutedController.playWrong()
        mutedController.playFlip()
        mutedController.playComplete()
        assertTrue("Muted controller must not trigger playback", played.isEmpty())
    }
}
