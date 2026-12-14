package com.enziidict.app.ui.components

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.network.SettingsDataStore
import com.enziidict.app.ui.theme.DarkSemanticColors
import com.enziidict.app.ui.theme.LightSemanticColors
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
            assertEquals(MascotVisualStyle.VECTOR_ANIMATED, store.settingsFlow.first().mascotVisualStyle)

            store.saveMascotAnimationsEnabled(false)
            store.saveMascotVisualStyle(MascotVisualStyle.ILLUSTRATED)
            val updated = store.settingsFlow.first()
            assertFalse(updated.mascotAnimationsEnabled)
            assertEquals(MascotVisualStyle.ILLUSTRATED, updated.mascotVisualStyle)

            store.saveMascotAnimationsEnabled(true)
            store.saveMascotVisualStyle(MascotVisualStyle.VECTOR_ANIMATED)
            val restored = store.settingsFlow.first()
            assertTrue(restored.mascotAnimationsEnabled)
            assertEquals(MascotVisualStyle.VECTOR_ANIMATED, restored.mascotVisualStyle)
        }
    }

    @Test
    fun rigPoseCalculator_drivesDistinctBodyPartsAndPropsPerMood() {
        val smartPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.SMART,
            level = MascotMotionLevel.EXPRESSIVE,
            wavePhase = 0.25f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f
        )
        assertTrue(smartPose.showGlasses)
        assertTrue(smartPose.showSparkles)

        val focusedSpeakingPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.FOCUSED,
            level = MascotMotionLevel.EXPRESSIVE,
            wavePhase = 0.4f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0.85f
        )
        assertTrue(focusedSpeakingPose.showHeadphones)
        assertTrue("Voice amplitude should open mouth", focusedSpeakingPose.mouthOpen > 0.4f)

        val sleepyPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.SLEEPY,
            level = MascotMotionLevel.STANDARD,
            wavePhase = 0.5f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f
        )
        assertTrue(sleepyPose.showSleepZzz)
        assertTrue(sleepyPose.eyelidCover >= 0.7f)

        val tappedPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.EXPRESSIVE,
            wavePhase = 0.1f,
            blinkProgress = 0.5f,
            tapBurst = 1f,
            speakingAmplitude = 0f
        )
        assertTrue(tappedPose.happyEyeArc)
        assertTrue(tappedPose.pawsRaised >= 0.85f)
        assertTrue(tappedPose.bodyBobFraction < -0.04f)

        val offPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.HAPPY,
            level = MascotMotionLevel.OFF,
            wavePhase = 0.5f,
            blinkProgress = 1f,
            tapBurst = 1f,
            speakingAmplitude = 0f
        )
        assertEquals(0f, offPose.bodyBobFraction, 0.0001f)
        assertEquals(0f, offPose.headTiltDeg, 0.0001f)
        assertFalse(offPose.showSparkles)
    }

    @Test
    fun actionChoreography_producesJumpArcShakeAndNeutralOffTransform() {
        val preSquash = MascotActionChoreography.evaluate(
            action = MascotAction.CELEBRATE_JUMP,
            progress = 0.14f,
            wavePhase = 0f,
            level = MascotMotionLevel.EXPRESSIVE
        )
        assertTrue("Anticipation should squash vertically", preSquash.scaleY < 1f)
        assertTrue("Anticipation should widen horizontally", preSquash.scaleX > 1f)

        val peakJump = MascotActionChoreography.evaluate(
            action = MascotAction.CELEBRATE_JUMP,
            progress = 0.38f,
            wavePhase = 0.3f,
            level = MascotMotionLevel.EXPRESSIVE
        )
        assertTrue("Peak jump should lift body well above ground shadow", peakJump.translationYFraction < -0.08f)
        assertTrue("Ground shadow should shrink while airborne", peakJump.shadowScale < 0.85f)
        assertTrue("Particle burst should activate mid-air", peakJump.particleBurst > 0.5f)

        val landSquash = MascotActionChoreography.evaluate(
            action = MascotAction.CELEBRATE_JUMP,
            progress = 0.70f,
            wavePhase = 0.6f,
            level = MascotMotionLevel.EXPRESSIVE
        )
        assertTrue("Landing should briefly squash", landSquash.scaleY < 1f)

        val wrongShake = MascotActionChoreography.evaluate(
            action = MascotAction.WRONG_OOPS,
            progress = 0.30f,
            wavePhase = 0.2f,
            level = MascotMotionLevel.STANDARD
        )
        assertTrue("Wrong answer shake should displace horizontally", kotlin.math.abs(wrongShake.translationXFraction) > 0.01f)

        val offTransform = MascotActionChoreography.evaluate(
            action = MascotAction.CELEBRATE_JUMP,
            progress = 0.38f,
            wavePhase = 0.5f,
            level = MascotMotionLevel.OFF
        )
        assertEquals(0f, offTransform.translationXFraction, 0.0001f)
        assertEquals(0f, offTransform.translationYFraction, 0.0001f)
        assertEquals(1f, offTransform.scaleX, 0.0001f)
        assertEquals(1f, offTransform.scaleY, 0.0001f)
    }

    @Test
    fun rigPoseCalculator_drivesActionPropsAndActionQuips() {
        val jumpPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.EXPRESSIVE,
            wavePhase = 0.2f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f,
            action = MascotAction.CELEBRATE_JUMP,
            actionProgress = 0.4f
        )
        assertTrue(jumpPose.sparkleEyes)
        assertTrue(jumpPose.showTrophyStarProp)
        assertTrue(jumpPose.confettiProgress > 0.2f)

        val studyPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.STANDARD,
            wavePhase = 0.2f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f,
            action = MascotAction.STUDY_START,
            actionProgress = 0.5f
        )
        assertTrue(studyPose.showBookProp)

        val listenPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.STANDARD,
            wavePhase = 0.25f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f,
            action = MascotAction.LISTEN_GROOVE,
            actionProgress = 1f
        )
        assertTrue(listenPose.showHeadphones)
        assertTrue(listenPose.showMusicNotes)

        val examPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.EXPRESSIVE,
            wavePhase = 0.3f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f,
            action = MascotAction.EXAM_CHEER,
            actionProgress = 0.6f
        )
        assertTrue(examPose.showGlasses)
        assertTrue(examPose.showTrophyStarProp)

        val wrongPose = DuiRigPoseCalculator.computePose(
            mood = MascotMood.INQUISITIVE,
            level = MascotMotionLevel.STANDARD,
            wavePhase = 0.1f,
            blinkProgress = 0f,
            tapBurst = 0f,
            speakingAmplitude = 0f,
            action = MascotAction.WRONG_OOPS,
            actionProgress = 0.35f
        )
        assertTrue(wrongPose.showSweatDrop)

        for (action in MascotAction.entries) {
            val quip = MascotQuipCatalog.quipForAction(action, MascotMood.HAPPY, 0)
            assertTrue("Quip should be non-blank for $action", quip.isNotBlank())
        }
    }

    @Test
    fun semanticColors_differCleanlyBetweenLightAndDarkModes() {
        assertTrue(LightSemanticColors.successContainer != DarkSemanticColors.successContainer)
        assertTrue(LightSemanticColors.onSuccessContainer != DarkSemanticColors.onSuccessContainer)
        assertTrue(LightSemanticColors.warningContainer != DarkSemanticColors.warningContainer)
        assertTrue(LightSemanticColors.errorSoftContainer != DarkSemanticColors.errorSoftContainer)
    }
}
