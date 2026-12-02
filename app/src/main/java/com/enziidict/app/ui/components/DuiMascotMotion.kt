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
    ILLUSTRATED("Ảnh vẽ");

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
    val showSparkles: Boolean = false
)

object DuiRigPoseCalculator {

    fun computePose(
        mood: MascotMood,
        level: MascotMotionLevel,
        wavePhase: Float,
        blinkProgress: Float,
        tapBurst: Float,
        speakingAmplitude: Float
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
                eyelidCover = if (mood == MascotMood.SLEEPY) 0.78f else if (mood == MascotMood.FOCUSED) 0.16f else 0f,
                pawsRaised = if (mood == MascotMood.HAPPY) 0.55f else 0f,
                blushAlpha = if (mood == MascotMood.HAPPY) 0.75f else 0.5f,
                mouthOpen = if (voice > 0.06f) (0.25f + 0.55f * voice).coerceIn(0f, 1f) else 0f,
                showGlasses = mood == MascotMood.SMART,
                showHeadphones = mood == MascotMood.FOCUSED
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

        val tapJump = -0.055f * burst
        val tapMouth = if (voice > 0.06f) {
            (0.2f + 0.75f * voice * (0.65f + 0.35f * abs(s2))).coerceIn(0f, 1f)
        } else {
            maxOf(basePose.mouthOpen, 0.52f * burst)
        }

        return basePose.copy(
            bodyBobFraction = (basePose.bodyBobFraction + tapJump).coerceIn(-0.11f, 0.04f),
            bodySquashX = basePose.bodySquashX - (0.04f * burst),
            bodySquashY = basePose.bodySquashY + (0.055f * burst),
            leftEarDeg = basePose.leftEarDeg - (14f * burst),
            rightEarDeg = basePose.rightEarDeg + (14f * burst),
            leftPawDeg = basePose.leftPawDeg + (32f * burst),
            rightPawDeg = basePose.rightPawDeg - (32f * burst),
            pawsRaised = maxOf(basePose.pawsRaised, 0.9f * burst),
            happyEyeArc = basePose.happyEyeArc || burst > 0.35f,
            eyelidCover = if (burst > 0.35f) 0f else basePose.eyelidCover,
            blushAlpha = (basePose.blushAlpha + 0.3f * burst).coerceIn(0f, 1f),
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

    fun quipFor(mood: MascotMood, tapCount: Int): String {
        val list = quipsByMood[mood] ?: quipsByMood.getValue(MascotMood.INQUISITIVE)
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
