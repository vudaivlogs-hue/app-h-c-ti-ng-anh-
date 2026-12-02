package com.enziidict.app.ui.components

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import java.util.concurrent.ConcurrentHashMap

val LocalMascotAnimationEnabled = compositionLocalOf { true }

enum class MascotMotionLevel {
    OFF,
    SUBTLE,
    STANDARD,
    EXPRESSIVE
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
