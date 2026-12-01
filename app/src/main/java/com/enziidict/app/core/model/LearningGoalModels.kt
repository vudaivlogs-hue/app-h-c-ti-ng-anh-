package com.enziidict.app.core.model

enum class LearningGoalTrack(
    val titleVi: String,
    val badgeText: String,
    val subtitleVi: String,
    val levelCodes: List<String>,
    val isHighLevel: Boolean,
    val duiBubbleVi: String
) {
    FOUNDATION_A1_A2(
        titleVi = "A1–A2 Nền tảng",
        badgeText = "A1–A2",
        subtitleVi = "Từ vựng cốt lõi hằng ngày, phát âm chuẩn và mẫu câu cơ bản.",
        levelCodes = listOf("A1", "A2"),
        isHighLevel = false,
        duiBubbleVi = "Tuyệt lắm! Chú Dúi sẽ xây nền tảng A1–A2 thật vững và dễ nhớ cùng bạn!"
    ),
    COMMUNICATION_B1_B2(
        titleVi = "B1–B2 Giao tiếp",
        badgeText = "B1–B2",
        subtitleVi = "Phản xạ công sở, du lịch, thảo luận và cụm từ tự nhiên.",
        levelCodes = listOf("B1", "B2"),
        isHighLevel = false,
        duiBubbleVi = "Lựa chọn chuẩn luôn! Cùng nâng phản xạ B1–B2 và giao tiếp tự tin mỗi ngày nhé!"
    ),
    ACADEMIC_C1_C2(
        titleVi = "C1–C2 Học thuật",
        badgeText = "C1–C2",
        subtitleVi = "Từ vựng chuyên sâu, sắc thái tinh tế và lập luận sắc bén.",
        levelCodes = listOf("C1", "C2"),
        isHighLevel = true,
        duiBubbleVi = "Chú Dúi đội mũ học giả sẵn sàng chinh phục C1–C2 đỉnh cao cùng bạn!"
    ),
    IELTS(
        titleVi = "IELTS",
        badgeText = "IELTS",
        subtitleVi = "Chủ đề học thuật, collocations ăn điểm và tư duy lập luận IELTS.",
        levelCodes = listOf("IELTS", "B2", "C1"),
        isHighLevel = true,
        duiBubbleVi = "Mục tiêu IELTS rất rõ ràng! Chú Dúi sẽ ưu tiên chủ đề học thuật & collocations cho bạn!"
    ),
    TOEIC(
        titleVi = "TOEIC",
        badgeText = "TOEIC",
        subtitleVi = "Từ vựng kinh doanh, văn phòng, hợp đồng và giao tiếp doanh nghiệp.",
        levelCodes = listOf("TOEIC", "B1", "B2"),
        isHighLevel = true,
        duiBubbleVi = "Chiến TOEIC thôi nào! Chú Dúi đã gom sẵn các chủ đề công sở & kinh doanh sát đề nhất!"
    );

    companion object {
        fun fromNameOrDefault(raw: String?): LearningGoalTrack {
            return entries.firstOrNull { it.name == raw } ?: COMMUNICATION_B1_B2
        }
    }
}

object LearningGoalDefaults {
    const val DEFAULT_STUDY_MINUTES = 10
    const val DEFAULT_DAILY_CARDS = 10

    val STUDY_MINUTES_OPTIONS: List<Int> = listOf(5, 10, 15, 30)
    val DAILY_CARDS_OPTIONS: List<Int> = listOf(5, 10, 15, 20, 30)

    fun recommendedCardsForMinutes(minutes: Int): Int = when {
        minutes <= 5 -> 5
        minutes <= 10 -> 10
        minutes <= 15 -> 15
        else -> 30
    }

    fun dailyXpGoalFor(studyMinutes: Int, dailyCards: Int): Int {
        val m = studyMinutes.coerceIn(5, 120)
        val c = dailyCards.coerceIn(5, 100)
        return (m * 3 + c * 2).coerceIn(30, 200)
    }

    fun commitmentBubbleVi(studyMinutes: Int, dailyCards: Int): String = when {
        studyMinutes <= 5 -> "Chỉ $studyMinutes phút & $dailyCards thẻ/ngày — nhẹ nhàng mà cực dễ giữ chuỗi Streak!"
        studyMinutes <= 10 -> "$studyMinutes phút & $dailyCards thẻ/ngày là nhịp độ vàng để tiến bộ đều đặn!"
        studyMinutes <= 15 -> "Cam kết $studyMinutes phút & $dailyCards thẻ/ngày rất tuyệt! Chú Dúi sẽ đồng hành sát nút!"
        else -> "Quyết tâm $studyMinutes phút & $dailyCards thẻ/ngày cực cháy! Bứt tốc trình độ thôi nào!"
    }
}
