package com.enziidict.app.core.model

enum class AchievementCategory(val labelVi: String) {
    STREAK("Chuỗi ngày học"),
    VOCAB("Vốn từ vựng"),
    MASTERY("Chinh phục chủ đề"),
    FOCUS("Kỷ luật Focus")
}

data class AchievementDefinition(
    val id: String,
    val category: AchievementCategory,
    val titleVi: String,
    val descriptionVi: String,
    val targetValue: Int,
    val unitLabelVi: String,
    val isMajorMilestone: Boolean = false
)

data class AchievementMetricsSnapshot(
    val bestStreak: Int,
    val learnedWordsCount: Int,
    val completedTopicsCount: Int,
    val advancedLevelsStudiedCount: Int,
    val focusDisciplineDaysCount: Int
)

data class AchievementBadgeUi(
    val definition: AchievementDefinition,
    val isUnlocked: Boolean,
    val unlockedDate: String?,
    val currentProgress: Int
) {
    val progressFraction: Float
        get() = if (isUnlocked) {
            1f
        } else {
            (currentProgress.toFloat() / definition.targetValue.coerceAtLeast(1).toFloat())
                .coerceIn(0f, 1f)
        }
}

object AchievementCatalog {
    const val STREAK_3 = "streak_3"
    const val STREAK_7 = "streak_7"
    const val STREAK_14 = "streak_14"
    const val STREAK_30 = "streak_30"
    const val VOCAB_25 = "vocab_25"
    const val VOCAB_100 = "vocab_100"
    const val VOCAB_300 = "vocab_300"
    const val TOPIC_COMPLETED_1 = "topic_completed_1"
    const val ADVANCED_LEVEL_UNLOCKED = "advanced_level_unlocked"
    const val FOCUS_DISCIPLINE_1 = "focus_discipline_1"
    const val FOCUS_DISCIPLINE_7 = "focus_discipline_7"

    val ALL: List<AchievementDefinition> = listOf(
        AchievementDefinition(
            id = STREAK_3,
            category = AchievementCategory.STREAK,
            titleVi = "Khởi đầu bền bỉ",
            descriptionVi = "Giữ lửa chuỗi ngày học liên tục 3 ngày.",
            targetValue = 3,
            unitLabelVi = "ngày"
        ),
        AchievementDefinition(
            id = STREAK_7,
            category = AchievementCategory.STREAK,
            titleVi = "Tuần lễ vàng",
            descriptionVi = "Đạt chuỗi 7 ngày giữ lửa liên tục không gián đoạn.",
            targetValue = 7,
            unitLabelVi = "ngày",
            isMajorMilestone = true
        ),
        AchievementDefinition(
            id = STREAK_14,
            category = AchievementCategory.STREAK,
            titleVi = "Thói quen thép",
            descriptionVi = "Duy trì thói quen học tiếng Anh 14 ngày liên tục.",
            targetValue = 14,
            unitLabelVi = "ngày",
            isMajorMilestone = true
        ),
        AchievementDefinition(
            id = STREAK_30,
            category = AchievementCategory.STREAK,
            titleVi = "Huyền thoại 30 ngày",
            descriptionVi = "Chinh phục cột mốc 30 ngày học liên tục cùng chú Dúi.",
            targetValue = 30,
            unitLabelVi = "ngày",
            isMajorMilestone = true
        ),
        AchievementDefinition(
            id = VOCAB_25,
            category = AchievementCategory.VOCAB,
            titleVi = "25 từ đầu tiên",
            descriptionVi = "Học và ôn tập thành công 25 từ vựng mới.",
            targetValue = 25,
            unitLabelVi = "từ"
        ),
        AchievementDefinition(
            id = VOCAB_100,
            category = AchievementCategory.VOCAB,
            titleVi = "Kho tàng 100 từ",
            descriptionVi = "Mở rộng vốn từ vựng tích lũy đạt 100 từ đã học.",
            targetValue = 100,
            unitLabelVi = "từ",
            isMajorMilestone = true
        ),
        AchievementDefinition(
            id = VOCAB_300,
            category = AchievementCategory.VOCAB,
            titleVi = "Bậc thầy 300 từ",
            descriptionVi = "Chinh phục mốc 300 từ vựng đã học và ôn tập.",
            targetValue = 300,
            unitLabelVi = "từ",
            isMajorMilestone = true
        ),
        AchievementDefinition(
            id = TOPIC_COMPLETED_1,
            category = AchievementCategory.MASTERY,
            titleVi = "Chinh phục chủ đề",
            descriptionVi = "Hoàn thành ôn/học trọn vẹn 1 chủ đề từ vựng mẫu.",
            targetValue = 1,
            unitLabelVi = "chủ đề"
        ),
        AchievementDefinition(
            id = ADVANCED_LEVEL_UNLOCKED,
            category = AchievementCategory.MASTERY,
            titleVi = "Chú Dúi Học Giả",
            descriptionVi = "Mở khóa và học từ vựng nhóm nâng cao (B2, C1, C2, IELTS hoặc TOEIC).",
            targetValue = 1,
            unitLabelVi = "nhóm"
        ),
        AchievementDefinition(
            id = FOCUS_DISCIPLINE_1,
            category = AchievementCategory.FOCUS,
            titleVi = "Vượt cám dỗ",
            descriptionVi = "Hoàn thành mục tiêu học để mở khóa app bị chặn trong ngày.",
            targetValue = 1,
            unitLabelVi = "ngày"
        ),
        AchievementDefinition(
            id = FOCUS_DISCIPLINE_7,
            category = AchievementCategory.FOCUS,
            titleVi = "7 ngày kỷ luật Focus",
            descriptionVi = "Hoàn thành mục tiêu mở khóa Focus App Lock đủ 7 ngày.",
            targetValue = 7,
            unitLabelVi = "ngày",
            isMajorMilestone = true
        )
    )

    private val byId = ALL.associateBy { it.id }

    fun findById(id: String): AchievementDefinition? = byId[id]
}

object AchievementEvaluator {

    fun currentValueFor(
        def: AchievementDefinition,
        snapshot: AchievementMetricsSnapshot
    ): Int = when (def.category) {
        AchievementCategory.STREAK -> snapshot.bestStreak.coerceAtLeast(0)
        AchievementCategory.VOCAB -> snapshot.learnedWordsCount.coerceAtLeast(0)
        AchievementCategory.MASTERY -> when (def.id) {
            AchievementCatalog.TOPIC_COMPLETED_1 -> snapshot.completedTopicsCount.coerceAtLeast(0)
            else -> snapshot.advancedLevelsStudiedCount.coerceAtLeast(0)
        }
        AchievementCategory.FOCUS -> snapshot.focusDisciplineDaysCount.coerceAtLeast(0)
    }

    fun evaluateUnlockedIds(snapshot: AchievementMetricsSnapshot): Set<String> {
        return AchievementCatalog.ALL
            .filter { def -> currentValueFor(def, snapshot) >= def.targetValue }
            .map { it.id }
            .toSet()
    }
}
