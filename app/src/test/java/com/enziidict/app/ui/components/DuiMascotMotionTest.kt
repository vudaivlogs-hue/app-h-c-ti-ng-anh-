package com.enziidict.app.ui.components

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.network.SettingsDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DuiMascotMotionTest {

    @Test
    fun motionProfiles_respectBoundsAndDistinctMoodChoreography() {
        for (mood in MascotMood.entries) {
            val off = MascotMotionSpecs.profileFor(mood, MascotMotionLevel.OFF)
            assertEquals(0f, off.floatAmplitudeDp)
            assertEquals(0f, off.tiltMinDeg)
            assertEquals(0f, off.tiltMaxDeg)
            assertEquals(1f, off.scaleMin)
            assertEquals(1f, off.scaleMax)
            assertFalse(off.showVectorAccent)

            val subtle = MascotMotionSpecs.profileFor(mood, MascotMotionLevel.SUBTLE)
            assertTrue("SUBTLE float should stay <= 2.0dp for $mood", subtle.floatAmplitudeDp in 0.1f..2.0f)
            assertFalse("SUBTLE should disable vector overlays for $mood", subtle.showVectorAccent)

            val expressive = MascotMotionSpecs.profileFor(mood, MascotMotionLevel.EXPRESSIVE)
            assertTrue("EXPRESSIVE float should stay <= 6.0dp for $mood", expressive.floatAmplitudeDp in 2.0f..6.0f)
            assertTrue("EXPRESSIVE should show vector accent for $mood", expressive.showVectorAccent)
        }

        val happyExpr = MascotMotionSpecs.profileFor(MascotMood.HAPPY, MascotMotionLevel.EXPRESSIVE)
        val sleepyExpr = MascotMotionSpecs.profileFor(MascotMood.SLEEPY, MascotMotionLevel.EXPRESSIVE)
        assertTrue(happyExpr.floatAmplitudeDp > sleepyExpr.floatAmplitudeDp)
        assertTrue(sleepyExpr.cycleDurationMs > happyExpr.cycleDurationMs)
    }

    @Test
    fun quipCatalogAndLottieFallback_workForEveryMood() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        for (mood in MascotMood.entries) {
            val q0 = MascotQuipCatalog.quipFor(mood, 0)
            val q1 = MascotQuipCatalog.quipFor(mood, 1)
            assertTrue(q0.isNotBlank())
            assertTrue(q1.isNotBlank())
            assertTrue(q0 != q1)

            val reaction = MascotQuipCatalog.reactionMoodFor(mood)
            assertTrue(reaction in MascotMood.entries)

            // When no optional Lottie JSON is bundled under assets/mascot/, resolver returns null safely
            assertNull(MascotLottieResolver.resolveExistingAsset(context, mood, null))
        }
    }

    @Test
    fun settingsDataStore_persistsMascotAnimationToggle() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val store = SettingsDataStore(context)

            assertTrue(store.settingsFlow.first().mascotAnimationsEnabled)

            store.saveMascotAnimationsEnabled(false)
            assertFalse(store.settingsFlow.first().mascotAnimationsEnabled)

            store.saveMascotAnimationsEnabled(true)
            assertTrue(store.settingsFlow.first().mascotAnimationsEnabled)
        }
    }
}
