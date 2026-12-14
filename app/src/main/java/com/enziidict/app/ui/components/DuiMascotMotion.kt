package com.enziidict.app.ui.components

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

enum class MascotVisualStyle(val labelVi: String) {
    VECTOR_ANIMATED("Hoạt hình 2D"),
    ILLUSTRATED("Dúi 3D tách nền");

    companion object {
        fun fromRaw(raw: String?): MascotVisualStyle =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) }
                ?: VECTOR_ANIMATED
    }
}

val LocalMascotAnimationEnabled = compositionLocalOf { true }
val LocalMascotVisualStyle = compositionLocalOf { MascotVisualStyle.VECTOR_ANIMATED }

enum class MascotMotionLevel {
    OFF,
    SUBTLE,
    STANDARD,
    EXPRESSIVE
}

enum class MascotAction(
    val labelVi: String,
    val isOneShot: Boolean,
    val durationMs: Int
) {
    IDLE("Thư giãn", false, 0),
    WELCOME_WAVE("Chào mừng", true, 1350),
    CELEBRATE_JUMP("Nhảy ăn mừng", true, 1200),
    STUDY_START("Vào học", true, 1100),
    LISTEN_GROOVE("Nghe nhịp", false, 0),
    EXAM_CHEER("Cổ vũ thi", true, 1200),
    THINKING_PEEK("Suy nghĩ", false, 0),
    WRONG_OOPS("Ối, thử lại", true, 950),
    TALKING_SPEAK("Đang nói", false, 0),
    SLEEPY_YAWN("Buồn ngủ", false, 0)
}

@Immutable
data class MascotActionTransform(
    val translationXFraction: Float = 0f,
    val translationYFraction: Float = 0f,
    val rotationDeg: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val shadowScale: Float = 1f,
    val shadowAlpha: Float = 1f,
    val particleBurst: Float = 0f
)

object MascotActionChoreography {

    fun evaluate(
        action: MascotAction,
        progress: Float,
        wavePhase: Float,
        level: MascotMotionLevel
    ): MascotActionTransform {
        if (level == MascotMotionLevel.OFF || action == MascotAction.IDLE) {
            return MascotActionTransform()
        }
        val scale = when (level) {
            MascotMotionLevel.OFF -> 0f
            MascotMotionLevel.SUBTLE -> 0.42f
            MascotMotionLevel.STANDARD -> 0.84f
            MascotMotionLevel.EXPRESSIVE -> 1.0f
        }
        val p = progress.coerceIn(0f, 1f)
        val w = wavePhase.coerceIn(0f, 1f) * 2f * PI.toFloat()

        return when (action) {
            MascotAction.IDLE -> MascotActionTransform()

            MascotAction.WELCOME_WAVE -> {
                val hop = when {
                    p < 0.14f -> 0.022f * (p / 0.14f)
                    p < 0.48f -> {
                        val t = (p - 0.14f) / 0.34f
                        -0.115f * sin(t * PI.toFloat())
                    }
                    p < 0.64f -> {
                        val t = (p - 0.48f) / 0.16f
                        0.018f * sin(t * PI.toFloat())
                    }
                    else -> 0f
                }
                val sx = when {
                    p < 0.14f -> 1f + 0.09f * (p / 0.14f)
                    p < 0.48f -> 1f - 0.055f * sin(((p - 0.14f) / 0.34f) * PI.toFloat())
                    p < 0.64f -> 1f + 0.06f * sin(((p - 0.48f) / 0.16f) * PI.toFloat())
                    else -> 1f
                }
                val sy = when {
                    p < 0.14f -> 1f - 0.085f * (p / 0.14f)
                    p < 0.48f -> 1f + 0.075f * sin(((p - 0.14f) / 0.34f) * PI.toFloat())
                    p < 0.64f -> 1f - 0.055f * sin(((p - 0.48f) / 0.16f) * PI.toFloat())
                    else -> 1f
                }
                val waveTilt = sin(p * 6f * PI.toFloat()) * (1f - p * 0.3f) * 6.5f
                val lift = (-hop).coerceAtLeast(0f)
                MascotActionTransform(
                    translationYFraction = hop * scale,
                    rotationDeg = waveTilt * scale,
                    scaleX = 1f + (sx - 1f) * scale,
                    scaleY = 1f + (sy - 1f) * scale,
                    shadowScale = (1f - lift * 2.4f * scale).coerceIn(0.62f, 1.06f),
                    shadowAlpha = (1f - lift * 2.8f * scale).coerceIn(0.45f, 1f),
                    particleBurst = sin(p * PI.toFloat()).coerceIn(0f, 1f) * scale
                )
            }

            MascotAction.CELEBRATE_JUMP -> {
                // 4-phase Duolingo jump: anticipation squash -> high air leap -> landing squash -> settle
                val (ty, sx, sy, rot, burst) = when {
                    p < 0.18f -> {
                        val t = p / 0.18f
                        val ease = sin(t * (PI.toFloat() / 2f))
                        Quintuple(0.03f * ease, 1f + 0.11f * ease, 1f - 0.11f * ease, -3f * ease, 0.15f * ease)
                    }
                    p < 0.58f -> {
                        val t = (p - 0.18f) / 0.40f
                        val arc = sin(t * PI.toFloat())
                        Quintuple(
                            -0.165f * arc,
                            1f - 0.065f * arc,
                            1f + 0.095f * arc,
                            7f * sin(t * 2f * PI.toFloat()),
                            0.35f + 0.65f * arc
                        )
                    }
                    p < 0.82f -> {
                        val t = (p - 0.58f) / 0.24f
                        val land = sin(t * PI.toFloat())
                        Quintuple(0.026f * land, 1f + 0.10f * land, 1f - 0.095f * land, -3.5f * land, (1f - t) * 0.65f)
                    }
                    else -> {
                        val t = (p - 0.82f) / 0.18f
                        val settle = sin(t * PI.toFloat())
                        Quintuple(-0.022f * settle, 1f - 0.02f * settle, 1f + 0.02f * settle, 2f * settle, (1f - t) * 0.2f)
                    }
                }
                val lift = (-ty).coerceAtLeast(0f)
                MascotActionTransform(
                    translationYFraction = ty * scale,
                    rotationDeg = rot * scale,
                    scaleX = 1f + (sx - 1f) * scale,
                    scaleY = 1f + (sy - 1f) * scale,
                    shadowScale = (1f - lift * 2.1f * scale).coerceIn(0.55f, 1.08f),
                    shadowAlpha = (1f - lift * 2.6f * scale).coerceIn(0.38f, 1f),
                    particleBurst = (burst * scale).coerceIn(0f, 1f)
                )
            }

            MascotAction.STUDY_START -> {
                val pulse = sin(p * 2f * PI.toFloat())
                val envelope = sin(p * PI.toFloat())
                val ty = -0.075f * abs(pulse) * envelope
                MascotActionTransform(
                    translationYFraction = ty * scale,
                    rotationDeg = 4.5f * sin(p * 3f * PI.toFloat()) * scale,
                    scaleX = 1f - 0.03f * envelope * scale,
                    scaleY = 1f + 0.045f * envelope * scale,
                    shadowScale = (1f - (-ty) * 1.9f * scale).coerceIn(0.75f, 1.03f),
                    shadowAlpha = (1f - (-ty) * 2.2f * scale).coerceIn(0.62f, 1f),
                    particleBurst = 0.65f * envelope * scale
                )
            }

            MascotAction.LISTEN_GROOVE -> {
                val groove = sin(w)
                val beat = abs(sin(w * 2f))
                MascotActionTransform(
                    translationXFraction = 0.024f * groove * scale,
                    translationYFraction = -0.035f * beat * scale,
                    rotationDeg = 6.2f * groove * scale,
                    scaleX = 1f + 0.028f * (1f - beat) * scale,
                    scaleY = 1f - 0.022f * (1f - beat) * scale,
                    shadowScale = (1f - 0.08f * beat * scale).coerceIn(0.84f, 1.02f),
                    shadowAlpha = (1f - 0.14f * beat * scale).coerceIn(0.78f, 1f),
                    particleBurst = (0.55f + 0.45f * beat) * scale
                )
            }

            MascotAction.EXAM_CHEER -> {
                // Double confident pump hop
                val hop1 = if (p < 0.45f) sin((p / 0.45f) * PI.toFloat()) else 0f
                val hop2 = if (p in 0.42f..0.90f) sin(((p - 0.42f) / 0.48f) * PI.toFloat()) else 0f
                val arc = maxOf(hop1 * 0.82f, hop2)
                val squash = if (p in 0.36f..0.50f) sin(((p - 0.36f) / 0.14f) * PI.toFloat()) else 0f
                MascotActionTransform(
                    translationYFraction = (-0.11f * arc + 0.02f * squash) * scale,
                    rotationDeg = (if (p < 0.45f) -5f * hop1 else 5f * hop2) * scale,
                    scaleX = 1f + (0.075f * squash - 0.04f * arc) * scale,
                    scaleY = 1f + (-0.075f * squash + 0.06f * arc) * scale,
                    shadowScale = (1f - 0.25f * arc * scale).coerceIn(0.65f, 1.05f),
                    shadowAlpha = (1f - 0.32f * arc * scale).coerceIn(0.50f, 1f),
                    particleBurst = arc * scale
                )
            }

            MascotAction.THINKING_PEEK -> {
                val sway = sin(w)
                MascotActionTransform(
                    translationXFraction = 0.02f * sway * scale,
                    translationYFraction = -0.022f * (0.5f + 0.5f * sway) * scale,
                    rotationDeg = (-6.5f + 5.5f * (0.5f + 0.5f * sway)) * scale,
                    scaleX = 1f,
                    scaleY = 1f + 0.02f * (0.5f + 0.5f * sway) * scale,
                    shadowScale = 0.96f,
                    shadowAlpha = 0.94f,
                    particleBurst = 0.7f * scale
                )
            }

            MascotAction.WRONG_OOPS -> {
                // Cute horizontal shake followed by a supportive nod
                val shakeEnv = if (p < 0.72f) sin((p / 0.72f) * PI.toFloat()) else 0f
                val shakeWave = sin(p * 5f * PI.toFloat()) * shakeEnv
                val recoverNod = if (p >= 0.72f) sin(((p - 0.72f) / 0.28f) * PI.toFloat()) else 0f
                MascotActionTransform(
                    translationXFraction = 0.085f * shakeWave * scale,
                    translationYFraction = 0.025f * shakeEnv * scale - 0.025f * recoverNod * scale,
                    rotationDeg = (8f * shakeWave) * scale,
                    scaleX = 1f + 0.04f * shakeEnv * scale,
                    scaleY = 1f - 0.045f * shakeEnv * scale,
                    shadowScale = 1.03f,
                    shadowAlpha = 0.95f,
                    particleBurst = shakeEnv * scale
                )
            }

            MascotAction.TALKING_SPEAK -> {
                val beat = abs(sin(w * 2f))
                MascotActionTransform(
                    translationYFraction = -0.026f * beat * scale,
                    rotationDeg = 3.2f * sin(w) * scale,
                    scaleX = 1f - 0.018f * beat * scale,
                    scaleY = 1f + 0.028f * beat * scale,
                    shadowScale = 0.95f,
                    shadowAlpha = 0.92f,
                    particleBurst = 0.45f * scale
                )
            }

            MascotAction.SLEEPY_YAWN -> {
                val breath = 0.5f + 0.5f * sin(w)
                MascotActionTransform(
                    translationYFraction = 0.012f * breath * scale,
                    rotationDeg = (-4.5f + 2.5f * breath) * scale,
                    scaleX = 1f + 0.032f * breath * scale,
                    scaleY = 1f - 0.024f * breath * scale,
                    shadowScale = 1.04f,
                    shadowAlpha = 0.96f,
                    particleBurst = 0.75f * scale
                )
            }
        }
    }
}

private data class Quintuple(
    val first: Float,
    val second: Float,
    val third: Float,
    val fourth: Float,
    val fifth: Float
)

@Immutable
data class DuiRigPose(
    val bodyBobFraction: Float = 0f,
    val bodySquashX: Float = 1f,
    val bodySquashY: Float = 1f,
    val headTiltDeg: Float = 0f,
    val leftEarDeg: Float = 0f,
    val rightEarDeg: Float = 0f,
    val leftPawDeg: Float = 0f,
    val rightPawDeg: Float = 0f,
    val pawsRaised: Float = 0f,
    val eyelidCover: Float = 0f,
    val happyEyeArc: Boolean = false,
    val pupilOffsetX: Float = 0f,
    val pupilOffsetY: Float = 0f,
    val blushAlpha: Float = 0.55f,
    val mouthOpen: Float = 0f,
    val showGlasses: Boolean = false,
    val showHeadphones: Boolean = false,
    val showCuriousMark: Boolean = false,
    val showSleepZzz: Boolean = false,
    val showSparkles: Boolean = false,
    val bodyOffsetXFraction: Float = 0f,
    val sparkleEyes: Boolean = false,
    val showBookProp: Boolean = false,
    val showMagnifierProp: Boolean = false,
    val showTrophyStarProp: Boolean = false,
    val showMusicNotes: Boolean = false,
    val showSweatDrop: Boolean = false,
    val confettiProgress: Float = 0f
)

object DuiRigPoseCalculator {

    fun computePose(
        mood: MascotMood,
        level: MascotMotionLevel,
        wavePhase: Float,
        blinkProgress: Float,
        tapBurst: Float,
        speakingAmplitude: Float,
        action: MascotAction = MascotAction.IDLE,
        actionProgress: Float = 0f
    ): DuiRigPose {
        val phaseRad = wavePhase.coerceIn(0f, 1f) * 2f * PI.toFloat()
        val s1 = sin(phaseRad)
        val s2 = sin(phaseRad * 2f)
        val motionScale = when (level) {
            MascotMotionLevel.OFF -> 0f
            MascotMotionLevel.SUBTLE -> 0.35f
            MascotMotionLevel.STANDARD -> 0.78f
            MascotMotionLevel.EXPRESSIVE -> 1.0f
        }
        val voice = speakingAmplitude.coerceIn(0f, 1f)
        if (level == MascotMotionLevel.OFF) {
            return DuiRigPose(
                eyelidCover = if (mood == MascotMood.SLEEPY || action == MascotAction.SLEEPY_YAWN) 0.78f else if (mood == MascotMood.FOCUSED) 0.16f else 0f,
                pawsRaised = if (mood == MascotMood.HAPPY) 0.55f else 0f,
                blushAlpha = if (mood == MascotMood.HAPPY) 0.75f else 0.5f,
                mouthOpen = if (voice > 0.06f) (0.25f + 0.55f * voice).coerceIn(0f, 1f) else 0f,
                showGlasses = mood == MascotMood.SMART || action == MascotAction.EXAM_CHEER,
                showHeadphones = mood == MascotMood.FOCUSED || action == MascotAction.LISTEN_GROOVE,
                showBookProp = action == MascotAction.STUDY_START,
                showMagnifierProp = action == MascotAction.THINKING_PEEK,
                showTrophyStarProp = action == MascotAction.EXAM_CHEER
            )
        }
        val burst = tapBurst.coerceIn(0f, 1f)
        val blink = blinkProgress.coerceIn(0f, 1f)

        val basePose = when (mood) {
            MascotMood.INQUISITIVE -> DuiRigPose(
                bodyBobFraction = (-0.018f * (0.5f + 0.5f * s1)) * motionScale,
                bodySquashX = 1f + (0.02f * s1 * motionScale),
                bodySquashY = 1f - (0.02f * s1 * motionScale),
                headTiltDeg = (-7f + 11f * (0.5f + 0.5f * s1)) * motionScale,
                leftEarDeg = (-8f * s1) * motionScale,
                rightEarDeg = (10f * s2) * motionScale,
                leftPawDeg = (-6f * s1) * motionScale,
                rightPawDeg = (24f + 8f * s2) * motionScale.coerceAtLeast(0.4f),
                pawsRaised = 0.25f,
                eyelidCover = blink,
                happyEyeArc = false,
                pupilOffsetX = 0.32f * s1 * motionScale,
                pupilOffsetY = -0.18f * motionScale,
                blushAlpha = 0.55f,
                mouthOpen = 0f,
                showCuriousMark = level != MascotMotionLevel.OFF && level != MascotMotionLevel.SUBTLE
            )

            MascotMood.FOCUSED -> DuiRigPose(
                bodyBobFraction = (-0.012f * (0.5f + 0.5f * s1)) * motionScale,
                bodySquashX = 1f + (0.018f * s1 * motionScale),
                bodySquashY = 1f - (0.018f * s1 * motionScale),
                headTiltDeg = (2.2f * s1) * motionScale,
                leftEarDeg = (-4f * s1) * motionScale,
                rightEarDeg = (4f * s1) * motionScale,
                leftPawDeg = (6f * s1) * motionScale,
                rightPawDeg = (-6f * s1) * motionScale,
                pawsRaised = 0.1f,
                eyelidCover = maxOf(blink, 0.16f),
                happyEyeArc = false,
                pupilOffsetX = 0f,
                pupilOffsetY = 0.1f,
                blushAlpha = 0.45f,
                mouthOpen = 0f,
                showHeadphones = true
            )

            MascotMood.HAPPY -> {
                val jump = abs(s1)
                DuiRigPose(
                    bodyBobFraction = (-0.048f * jump) * motionScale,
                    bodySquashX = 1f + (0.045f * (1f - jump * 2f) * motionScale),
                    bodySquashY = 1f - (0.045f * (1f - jump * 2f) * motionScale),
                    headTiltDeg = (6.5f * s1) * motionScale,
                    leftEarDeg = (-12f * s2) * motionScale,
                    rightEarDeg = (12f * s2) * motionScale,
                    leftPawDeg = (18f + 22f * s2) * motionScale.coerceAtLeast(0.5f),
                    rightPawDeg = (-18f - 22f * s2) * motionScale.coerceAtLeast(0.5f),
                    pawsRaised = 0.85f,
                    eyelidCover = blink,
                    happyEyeArc = level == MascotMotionLevel.EXPRESSIVE && jump > 0.72f,
                    pupilOffsetX = 0f,
                    pupilOffsetY = -0.15f,
                    blushAlpha = 0.85f,
                    mouthOpen = (0.35f + 0.25f * jump) * motionScale.coerceAtLeast(0.4f),
                    showSparkles = level != MascotMotionLevel.OFF && level != MascotMotionLevel.SUBTLE
                )
            }

            MascotMood.SLEEPY -> {
                val slowBreath = 0.5f + 0.5f * s1
                DuiRigPose(
                    bodyBobFraction = (0.01f * slowBreath) * motionScale,
                    bodySquashX = 1f + (0.032f * slowBreath * motionScale),
                    bodySquashY = 1f - (0.025f * slowBreath * motionScale),
                    headTiltDeg = (-6.5f + 3f * slowBreath) * motionScale.coerceAtLeast(0.5f),
                    leftEarDeg = -10f,
                    rightEarDeg = 10f,
                    leftPawDeg = -4f,
                    rightPawDeg = 4f,
                    pawsRaised = 0f,
                    eyelidCover = maxOf(blink, 0.72f + 0.22f * slowBreath),
                    happyEyeArc = false,
                    pupilOffsetX = 0f,
                    pupilOffsetY = 0.25f,
                    blushAlpha = 0.42f,
                    mouthOpen = if (s1 > 0.78f && level != MascotMotionLevel.OFF) 0.28f * motionScale else 0.06f,
                    showSleepZzz = level != MascotMotionLevel.OFF
                )
            }

            MascotMood.SMART -> DuiRigPose(
                bodyBobFraction = (-0.024f * (0.5f + 0.5f * s1)) * motionScale,
                bodySquashX = 1f + (0.02f * s1 * motionScale),
                bodySquashY = 1f - (0.02f * s1 * motionScale),
                headTiltDeg = (-3.5f + 6f * (0.5f + 0.5f * s1)) * motionScale,
                leftEarDeg = (-6f * s1) * motionScale,
                rightEarDeg = (7f * s1) * motionScale,
                leftPawDeg = (10f * s1) * motionScale,
                rightPawDeg = (22f + 8f * s1) * motionScale.coerceAtLeast(0.5f),
                pawsRaised = 0.32f,
                eyelidCover = blink,
                happyEyeArc = false,
                pupilOffsetX = 0.2f * s1 * motionScale,
                pupilOffsetY = -0.08f,
                blushAlpha = 0.58f,
                mouthOpen = 0.08f,
                showGlasses = true,
                showSparkles = level == MascotMotionLevel.EXPRESSIVE
            )
        }

        val p = actionProgress.coerceIn(0f, 1f)
        val actTransform = MascotActionChoreography.evaluate(
            action = action,
            progress = p,
            wavePhase = wavePhase,
            level = level
        )

        val actionPose = when (action) {
            MascotAction.IDLE -> basePose

            MascotAction.WELCOME_WAVE -> {
                val wave = sin(p * 6f * PI.toFloat())
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = (-6f + 10f * (0.5f + 0.5f * wave)) * motionScale,
                    leftEarDeg = -10f * motionScale,
                    rightEarDeg = (14f + 10f * wave) * motionScale,
                    leftPawDeg = 12f * motionScale,
                    rightPawDeg = (36f + 26f * wave) * motionScale.coerceAtLeast(0.5f),
                    pawsRaised = 0.88f,
                    eyelidCover = 0f,
                    happyEyeArc = false,
                    sparkleEyes = p in 0.10f..0.86f,
                    blushAlpha = 0.86f,
                    mouthOpen = (0.45f + 0.22f * abs(wave)) * motionScale.coerceAtLeast(0.5f),
                    showSparkles = true,
                    confettiProgress = sin(p * PI.toFloat()) * 0.65f
                )
            }

            MascotAction.CELEBRATE_JUMP -> {
                val inAir = p in 0.14f..0.78f
                val arms = if (p < 0.16f) 0.2f else if (p < 0.80f) 1.0f else 0.72f
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = actTransform.rotationDeg,
                    leftEarDeg = (-18f * actTransform.particleBurst) * motionScale,
                    rightEarDeg = (18f * actTransform.particleBurst) * motionScale,
                    leftPawDeg = (30f * arms) * motionScale.coerceAtLeast(0.6f),
                    rightPawDeg = (-30f * arms) * motionScale.coerceAtLeast(0.6f),
                    pawsRaised = arms,
                    eyelidCover = 0f,
                    happyEyeArc = p > 0.72f && p < 0.90f,
                    sparkleEyes = inAir,
                    blushAlpha = 0.92f,
                    mouthOpen = if (inAir) 0.82f else 0.42f,
                    showSparkles = true,
                    showTrophyStarProp = p in 0.14f..0.88f,
                    confettiProgress = p
                )
            }

            MascotAction.STUDY_START -> {
                val env = sin(p * PI.toFloat())
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = 5f * sin(p * 2f * PI.toFloat()) * motionScale,
                    leftPawDeg = 18f * env * motionScale,
                    rightPawDeg = 28f * motionScale.coerceAtLeast(0.5f),
                    pawsRaised = 0.45f + 0.25f * env,
                    blushAlpha = 0.7f,
                    mouthOpen = 0.28f * env,
                    showBookProp = true,
                    showSparkles = env > 0.35f
                )
            }

            MascotAction.LISTEN_GROOVE -> basePose.copy(
                bodyOffsetXFraction = actTransform.translationXFraction,
                bodyBobFraction = actTransform.translationYFraction,
                bodySquashX = actTransform.scaleX,
                bodySquashY = actTransform.scaleY,
                headTiltDeg = 8.5f * s1 * motionScale,
                leftEarDeg = -9f * s1 * motionScale,
                rightEarDeg = 9f * s1 * motionScale,
                leftPawDeg = 16f * s2 * motionScale,
                rightPawDeg = -16f * s2 * motionScale,
                pawsRaised = 0.42f,
                eyelidCover = maxOf(blink, 0.14f),
                mouthOpen = 0.12f,
                showHeadphones = true,
                showMusicNotes = level != MascotMotionLevel.OFF
            )

            MascotAction.EXAM_CHEER -> {
                val env = sin(p * PI.toFloat())
                val pump = abs(sin(p * 2f * PI.toFloat()))
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = actTransform.rotationDeg,
                    leftEarDeg = -12f * pump * motionScale,
                    rightEarDeg = 12f * pump * motionScale,
                    leftPawDeg = (22f + 22f * pump) * motionScale.coerceAtLeast(0.5f),
                    rightPawDeg = (-22f - 22f * pump) * motionScale.coerceAtLeast(0.5f),
                    pawsRaised = 0.85f * env.coerceAtLeast(0.45f),
                    sparkleEyes = pump > 0.45f,
                    blushAlpha = 0.82f,
                    mouthOpen = 0.48f * pump + 0.18f,
                    showGlasses = true,
                    showTrophyStarProp = true,
                    showSparkles = true,
                    confettiProgress = if (env > 0.3f) p else 0f
                )
            }

            MascotAction.THINKING_PEEK -> basePose.copy(
                bodyOffsetXFraction = actTransform.translationXFraction,
                bodyBobFraction = actTransform.translationYFraction,
                bodySquashX = actTransform.scaleX,
                bodySquashY = actTransform.scaleY,
                headTiltDeg = (-11f + 9f * (0.5f + 0.5f * s1)) * motionScale,
                leftEarDeg = -6f * s1 * motionScale,
                rightEarDeg = 12f * s1 * motionScale,
                rightPawDeg = (30f + 8f * s2) * motionScale.coerceAtLeast(0.5f),
                pawsRaised = 0.45f,
                pupilOffsetX = 0.42f * s1 * motionScale,
                pupilOffsetY = -0.25f * motionScale,
                showMagnifierProp = true,
                showCuriousMark = true
            )

            MascotAction.WRONG_OOPS -> {
                val shakeEnv = if (p < 0.72f) sin((p / 0.72f) * PI.toFloat()) else 0f
                basePose.copy(
                    bodyOffsetXFraction = actTransform.translationXFraction,
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = actTransform.rotationDeg,
                    leftEarDeg = -22f * shakeEnv * motionScale,
                    rightEarDeg = 22f * shakeEnv * motionScale,
                    leftPawDeg = -18f * shakeEnv * motionScale,
                    rightPawDeg = 18f * shakeEnv * motionScale,
                    pawsRaised = 0.25f * shakeEnv,
                    eyelidCover = maxOf(blink, 0.34f * shakeEnv),
                    pupilOffsetX = -0.35f * sin(p * 5f * PI.toFloat()) * shakeEnv,
                    pupilOffsetY = 0.18f * shakeEnv,
                    blushAlpha = 0.75f,
                    mouthOpen = 0.22f * shakeEnv,
                    showSweatDrop = shakeEnv > 0.25f,
                    showCuriousMark = p >= 0.72f
                )
            }

            MascotAction.TALKING_SPEAK -> {
                val speakEnv = voice.coerceAtLeast(0.35f + 0.35f * abs(s2))
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = 4.5f * s1 * motionScale,
                    leftPawDeg = 20f * s2 * motionScale,
                    rightPawDeg = -14f * s1 * motionScale,
                    pawsRaised = 0.48f,
                    eyelidCover = blink,
                    mouthOpen = (0.28f + 0.65f * speakEnv * (0.65f + 0.35f * abs(s2))).coerceIn(0f, 1f),
                    showHeadphones = mood == MascotMood.FOCUSED
                )
            }

            MascotAction.SLEEPY_YAWN -> {
                val slow = 0.5f + 0.5f * s1
                basePose.copy(
                    bodyBobFraction = actTransform.translationYFraction,
                    bodySquashX = actTransform.scaleX,
                    bodySquashY = actTransform.scaleY,
                    headTiltDeg = (-7f + 3f * slow) * motionScale,
                    eyelidCover = maxOf(blink, 0.76f + 0.20f * slow),
                    mouthOpen = if (s1 > 0.68f) 0.42f * motionScale else 0.08f,
                    showSleepZzz = true
                )
            }
        }

        val tapJump = -0.055f * burst
        val tapMouth = if (voice > 0.06f) {
            (0.2f + 0.75f * voice * (0.65f + 0.35f * abs(s2))).coerceIn(0f, 1f)
        } else {
            maxOf(actionPose.mouthOpen, 0.52f * burst)
        }

        return actionPose.copy(
            bodyBobFraction = (actionPose.bodyBobFraction + tapJump).coerceIn(-0.20f, 0.05f),
            bodySquashX = actionPose.bodySquashX - (0.04f * burst),
            bodySquashY = actionPose.bodySquashY + (0.055f * burst),
            leftEarDeg = actionPose.leftEarDeg - (14f * burst),
            rightEarDeg = actionPose.rightEarDeg + (14f * burst),
            leftPawDeg = actionPose.leftPawDeg + (32f * burst),
            rightPawDeg = actionPose.rightPawDeg - (32f * burst),
            pawsRaised = maxOf(actionPose.pawsRaised, 0.9f * burst),
            happyEyeArc = actionPose.happyEyeArc || burst > 0.35f,
            sparkleEyes = actionPose.sparkleEyes || burst > 0.25f,
            eyelidCover = if (burst > 0.35f) 0f else actionPose.eyelidCover,
            blushAlpha = (actionPose.blushAlpha + 0.3f * burst).coerceIn(0f, 1f),
            mouthOpen = tapMouth
        )
    }
}

data class MascotMotionProfile(
    val floatAmplitudeDp: Float,
    val tiltMinDeg: Float,
    val tiltMaxDeg: Float,
    val scaleMin: Float,
    val scaleMax: Float,
    val cycleDurationMs: Int,
    val showVectorAccent: Boolean
)

object MascotMotionSpecs {

    fun profileFor(mood: MascotMood, level: MascotMotionLevel): MascotMotionProfile {
        if (level == MascotMotionLevel.OFF) {
            return MascotMotionProfile(
                floatAmplitudeDp = 0f,
                tiltMinDeg = 0f,
                tiltMaxDeg = 0f,
                scaleMin = 1f,
                scaleMax = 1f,
                cycleDurationMs = 2000,
                showVectorAccent = false
            )
        }

        val scaleFactor = when (level) {
            MascotMotionLevel.OFF -> 0f
            MascotMotionLevel.SUBTLE -> 0.32f
            MascotMotionLevel.STANDARD -> 0.72f
            MascotMotionLevel.EXPRESSIVE -> 1.0f
        }
        val showAccent = level == MascotMotionLevel.STANDARD || level == MascotMotionLevel.EXPRESSIVE

        return when (mood) {
            MascotMood.INQUISITIVE -> {
                MascotMotionProfile(
                    floatAmplitudeDp = (3.4f * scaleFactor).coerceAtMost(6f),
                    tiltMinDeg = -4.5f * scaleFactor,
                    tiltMaxDeg = 3.5f * scaleFactor,
                    scaleMin = 1f,
                    scaleMax = 1f + (0.025f * scaleFactor),
                    cycleDurationMs = 1900,
                    showVectorAccent = showAccent
                )
            }
            MascotMood.FOCUSED -> {
                MascotMotionProfile(
                    floatAmplitudeDp = (2.2f * scaleFactor).coerceAtMost(6f),
                    tiltMinDeg = -1.2f * scaleFactor,
                    tiltMaxDeg = 1.2f * scaleFactor,
                    scaleMin = 1f,
                    scaleMax = 1f + (0.028f * scaleFactor),
                    cycleDurationMs = 2400,
                    showVectorAccent = showAccent
                )
            }
            MascotMood.HAPPY -> {
                MascotMotionProfile(
                    floatAmplitudeDp = (5.6f * scaleFactor).coerceAtMost(6f),
                    tiltMinDeg = -5.0f * scaleFactor,
                    tiltMaxDeg = 5.0f * scaleFactor,
                    scaleMin = 1f - (0.02f * scaleFactor),
                    scaleMax = 1f + (0.048f * scaleFactor),
                    cycleDurationMs = 1150,
                    showVectorAccent = showAccent
                )
            }
            MascotMood.SLEEPY -> {
                MascotMotionProfile(
                    floatAmplitudeDp = (2.4f * scaleFactor).coerceAtMost(6f),
                    tiltMinDeg = -5.0f * scaleFactor,
                    tiltMaxDeg = 1.5f * scaleFactor,
                    scaleMin = 1f,
                    scaleMax = 1f + (0.022f * scaleFactor),
                    cycleDurationMs = 3100,
                    showVectorAccent = showAccent
                )
            }
            MascotMood.SMART -> {
                MascotMotionProfile(
                    floatAmplitudeDp = (3.8f * scaleFactor).coerceAtMost(6f),
                    tiltMinDeg = -2.2f * scaleFactor,
                    tiltMaxDeg = 2.2f * scaleFactor,
                    scaleMin = 1f,
                    scaleMax = 1f + (0.032f * scaleFactor),
                    cycleDurationMs = 2100,
                    showVectorAccent = showAccent
                )
            }
        }
    }
}

object MascotQuipCatalog {

    private val quipsByMood: Map<MascotMood, List<String>> = mapOf(
        MascotMood.INQUISITIVE to listOf(
            "Chạm từ nào chưa chắc? Dúi tra giúp liền!",
            "Hôm nay ta khám phá thêm 5 từ mới nhé!",
            "Hỏi nhỏ nè: bạn đã ôn thẻ đến hạn chưa?"
        ),
        MascotMood.FOCUSED to listOf(
            "Hít thở sâu và tập trung cùng Dúi nào!",
            "Cứ bình tĩnh, từng câu một thật chắc nhé!",
            "Đang vào guồng rồi đó — giữ vững nhịp độ!"
        ),
        MascotMood.HAPPY to listOf(
            "Quá đỉnh! Dúi vỗ tay cổ vũ bạn nè!",
            "Chuỗi tiến độ đang rất đẹp — tiếp tục phát huy!",
            "Học vui như vậy mới mau lên trình chứ!"
        ),
        MascotMood.SLEEPY to listOf(
            "Khò... Dúi sắp ngủ gật rồi, học nhẹ 3 phút thôi?",
            "Nếu mệt thì nghỉ xíu rồi giữ lửa Streak nha!",
            "Muộn rồi đó — ôn vài thẻ nhanh rồi đi ngủ nhé!"
        ),
        MascotMood.SMART to listOf(
            "Thử thách nâng cao? Dúi tin bạn cân đẹp!",
            "Từ vựng học thuật giúp nâng band cực nhanh!",
            "Phong độ đỉnh cao — chinh phục mục tiêu thôi!"
        )
    )

    private val quipsByAction: Map<MascotAction, List<String>> = mapOf(
        MascotAction.WELCOME_WAVE to listOf(
            "Chào bạn! Hôm nay mình cùng học thật vui nhé!",
            "Chú Dúi có mặt đây! Bắt đầu bài học thôi nào!"
        ),
        MascotAction.CELEBRATE_JUMP to listOf(
            "Xuất sắc quá đi! Dúi nhảy ăn mừng với bạn nè!",
            "Chuẩn không cần chỉnh! Tiếp tục phong độ nha!"
        ),
        MascotAction.STUDY_START to listOf(
            "Mở sổ ra nào! Từng bước nhỏ tạo bứt phá lớn!",
            "Hôm nay mục tiêu nhẹ nhàng mà chắc kiến thức nhé!"
        ),
        MascotAction.LISTEN_GROOVE to listOf(
            "Đeo tai nghe cùng Dúi bắt trọn từng âm điệu nhé!",
            "Nghe kỹ nối âm và trọng âm trong câu nè!"
        ),
        MascotAction.EXAM_CHEER to listOf(
            "Bình tĩnh, tự tin — Dúi tin bạn đạt band thật cao!",
            "Sẵn sàng chinh phục đề thi cùng chú Dúi nha!"
        ),
        MascotAction.THINKING_PEEK to listOf(
            "Hmm... để Dúi soi kỹ từ này cùng bạn nhé!",
            "Tra cứu thật nhanh rồi lưu ngay vào bộ nhớ nào!"
        ),
        MascotAction.WRONG_OOPS to listOf(
            "Suýt chút nữa thôi! Đọc gợi ý rồi thử lại nha!",
            "Sai một câu để nhớ lâu gấp đôi — cố lên nào!"
        ),
        MascotAction.TALKING_SPEAK to listOf(
            "Nói to rõ ràng lên nào, Dúi đang lắng nghe bạn!",
            "Tuyệt! Cứ nói tự nhiên từng cụm nhịp một nhé!"
        ),
        MascotAction.SLEEPY_YAWN to listOf(
            "Khò... Dúi hơi buồn ngủ rồi, ôn nhẹ vài phút nhé!",
            "Nghỉ ngơi giữ sức rồi mai học tiếp thật sung nha!"
        )
    )

    fun quipFor(mood: MascotMood, tapCount: Int): String {
        val list = quipsByMood[mood] ?: quipsByMood.getValue(MascotMood.INQUISITIVE)
        val idx = tapCount.coerceAtLeast(0) % list.size
        return list[idx]
    }

    fun quipForAction(action: MascotAction, mood: MascotMood, tapCount: Int): String {
        if (action == MascotAction.IDLE) return quipFor(mood, tapCount)
        val list = quipsByAction[action] ?: return quipFor(mood, tapCount)
        val idx = tapCount.coerceAtLeast(0) % list.size
        return list[idx]
    }

    fun reactionMoodFor(currentMood: MascotMood): MascotMood = when (currentMood) {
        MascotMood.SLEEPY -> MascotMood.INQUISITIVE
        MascotMood.INQUISITIVE, MascotMood.FOCUSED -> MascotMood.HAPPY
        MascotMood.HAPPY -> MascotMood.HAPPY
        MascotMood.SMART -> MascotMood.SMART
    }
}

object MascotLottieResolver {

    private val cachedAvailableAssets = ConcurrentHashMap<String, Boolean>()

    fun defaultAssetPath(mood: MascotMood): String =
        "mascot/lottie_dui_${mood.name.lowercase()}.json"

    fun resolveExistingAsset(
        context: Context,
        mood: MascotMood,
        explicitPath: String?
    ): String? {
        val candidate = explicitPath?.trim()?.takeIf { it.isNotEmpty() } ?: defaultAssetPath(mood)
        val exists = cachedAvailableAssets.getOrPut(candidate) {
            runCatching {
                context.assets.open(candidate).use { true }
            }.getOrDefault(false)
        }
        return if (exists) candidate else null
    }
}
