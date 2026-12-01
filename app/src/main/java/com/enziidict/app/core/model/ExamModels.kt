package com.enziidict.app.core.model

import kotlin.math.roundToInt

/**
 * Extensible Exam & Level tracks for Exam Hub & Mock Tests.
 * Adding a new certification or CEFR band only requires adding a new entry and spec mapping.
 */
enum class ExamTrack(
    val code: String,
    val labelVi: String,
    val shortLabel: String,
    val subtitleVi: String,
    val isHighLevel: Boolean
) {
    A1_B1(
        code = "A1_B1",
        labelVi = "A1–B1",
        shortLabel = "A1–B1",
        subtitleVi = "Nền tảng & Giao tiếp hằng ngày (CEFR A1–B1)",
        isHighLevel = false
    ),
    B2_C2(
        code = "B2_C2",
        labelVi = "B2–C2",
        shortLabel = "B2–C2",
        subtitleVi = "Trung cao cấp & Học thuật chuyên sâu (CEFR B2–C2)",
        isHighLevel = true
    ),
    IELTS(
        code = "IELTS",
        labelVi = "IELTS",
        shortLabel = "IELTS",
        subtitleVi = "Luyện thi chuẩn quốc tế Academic & General",
        isHighLevel = true
    ),
    TOEIC(
        code = "TOEIC",
        labelVi = "TOEIC",
        shortLabel = "TOEIC",
        subtitleVi = "Tiếng Anh thương mại, văn phòng & doanh nghiệp",
        isHighLevel = true
    );

    companion object {
        fun fromCode(code: String?): ExamTrack {
            val normalized = code?.trim()?.uppercase()
            return entries.firstOrNull { it.code == normalized } ?: IELTS
        }

        fun fromGoalTrack(goalTrack: LearningGoalTrack): ExamTrack = when (goalTrack) {
            LearningGoalTrack.FOUNDATION_A1_A2 -> A1_B1
            LearningGoalTrack.COMMUNICATION_B1_B2 -> B2_C2
            LearningGoalTrack.ACADEMIC_C1_C2 -> B2_C2
            LearningGoalTrack.IELTS -> IELTS
            LearningGoalTrack.TOEIC -> TOEIC
        }
    }
}

enum class ExamSkill(
    val code: String,
    val labelVi: String
) {
    READING("READING", "Reading"),
    LISTENING("LISTENING", "Listening"),
    WRITING("WRITING", "Writing"),
    SPEAKING("SPEAKING", "Speaking");

    companion object {
        fun fromCode(code: String?): ExamSkill {
            val normalized = code?.trim()?.uppercase()
            return entries.firstOrNull { it.code == normalized } ?: READING
        }
    }
}

data class ExamStandardSpec(
    val durationMinutes: Int,
    val sectionsCount: Int,
    val officialQuestionsCount: Int,
    val structureSummaryVi: String,
    val instructionsVi: List<String>
)

object ExamStandards {
    fun specFor(track: ExamTrack, skill: ExamSkill): ExamStandardSpec = when (track) {
        ExamTrack.IELTS -> when (skill) {
            ExamSkill.READING -> ExamStandardSpec(
                durationMinutes = 60,
                sectionsCount = 3,
                officialQuestionsCount = 40,
                structureSummaryVi = "3 bài đọc · 40 câu · 60 phút",
                instructionsVi = listOf(
                    "Thời gian tiêu chuẩn IELTS Reading là 60 phút cho 3 bài đọc học thuật.",
                    "Chú ý các dạng True/False/Not Given, ý chính đoạn và suy luận từ ngữ cảnh.",
                    "Đồng hồ sẽ đếm ngược liên tục và tự nộp bài khi hết 60 phút."
                )
            )
            ExamSkill.LISTENING -> ExamStandardSpec(
                durationMinutes = 30,
                sectionsCount = 4,
                officialQuestionsCount = 40,
                structureSummaryVi = "4 phần nghe · 40 câu · 30 phút",
                instructionsVi = listOf(
                    "Chuẩn IELTS Listening gồm 4 phần từ hội thoại đời sống tới bài giảng học thuật.",
                    "Bấm phát audio ở từng phần để nghe hội thoại/bài nói trước khi chọn đáp án.",
                    "Transcript sẽ được mở khóa sau khi nộp bài để bạn đối chiếu chi tiết."
                )
            )
            ExamSkill.WRITING -> ExamStandardSpec(
                durationMinutes = 60,
                sectionsCount = 2,
                officialQuestionsCount = 2,
                structureSummaryVi = "2 bài viết (Task 1 & Task 2) · 60 phút",
                instructionsVi = listOf(
                    "Task 1 khuyên dùng ~20 phút (tối thiểu 150 từ); Task 2 khuyên dùng ~40 phút (tối thiểu 250 từ).",
                    "Bộ đếm từ trực tiếp giúp bạn kiểm soát độ dài đạt chuẩn Band.",
                    "Khi nộp bài, hệ thống (hoặc Gemini AI nếu có API Key) sẽ chấm và sửa chi tiết."
                )
            )
            ExamSkill.SPEAKING -> ExamStandardSpec(
                durationMinutes = 12,
                sectionsCount = 3,
                officialQuestionsCount = 3,
                structureSummaryVi = "3 phần (Part 1, 2, 3) · 12 phút",
                instructionsVi = listOf(
                    "Gồm 3 phần chuẩn IELTS: Phỏng vấn ngắn (Part 1), Cue Card 2 phút (Part 2), Thảo luận mở rộng (Part 3).",
                    "Có thể nghe câu hỏi mẫu của giám khảo qua loa, thu âm giọng nói hoặc nhập câu trả lời.",
                    "Hệ thống đánh giá độ trôi chảy, từ vựng và gợi ý câu trả lời tự nhiên."
                )
            )
        }

        ExamTrack.TOEIC -> when (skill) {
            ExamSkill.LISTENING -> ExamStandardSpec(
                durationMinutes = 45,
                sectionsCount = 4,
                officialQuestionsCount = 100,
                structureSummaryVi = "4 phần · 100 câu · 45 phút",
                instructionsVi = listOf(
                    "Chuẩn TOEIC Listening 45 phút với tình huống văn phòng, hội họp, thông báo.",
                    "Nghe kỹ từ khóa về thời gian, địa điểm, người phụ trách và hành động tiếp theo.",
                    "Transcript sẽ hiển thị sau khi nộp bài để ôn tập từ vựng kinh doanh."
                )
            )
            ExamSkill.READING -> ExamStandardSpec(
                durationMinutes = 75,
                sectionsCount = 3,
                officialQuestionsCount = 100,
                structureSummaryVi = "3 phần · 100 câu · 75 phút",
                instructionsVi = listOf(
                    "Chuẩn TOEIC Reading 75 phút gồm Hoàn thành câu, Điền đoạn và Đọc hiểu email/thông báo.",
                    "Phân bổ thời gian hợp lý giữa ngữ pháp từ loại và đọc hiểu văn bản doanh nghiệp."
                )
            )
            ExamSkill.WRITING -> ExamStandardSpec(
                durationMinutes = 60,
                sectionsCount = 3,
                officialQuestionsCount = 8,
                structureSummaryVi = "3 phần · 8 câu · 60 phút",
                instructionsVi = listOf(
                    "Luyện viết email phản hồi khách hàng và bài luận quan điểm nơi công sở.",
                    "Giữ văn phong trang trọng, rõ cấu trúc mở – thân – kết."
                )
            )
            ExamSkill.SPEAKING -> ExamStandardSpec(
                durationMinutes = 20,
                sectionsCount = 5,
                officialQuestionsCount = 11,
                structureSummaryVi = "5 dạng · 11 câu · 20 phút",
                instructionsVi = listOf(
                    "Gồm đọc thông báo, phản hồi tình huống khách hàng và nêu giải pháp công việc.",
                    "Chú ý ngữ điệu rõ ràng, tốc độ ổn định và từ nối logic."
                )
            )
        }

        ExamTrack.A1_B1 -> when (skill) {
            ExamSkill.READING -> ExamStandardSpec(
                durationMinutes = 35,
                sectionsCount = 3,
                officialQuestionsCount = 25,
                structureSummaryVi = "3 bài đọc · 25 câu · 35 phút",
                instructionsVi = listOf(
                    "Bài đọc sát chủ đề đời sống, du lịch và công việc cơ bản trình độ A1–B1.",
                    "Đọc câu hỏi trước khi tìm thông tin tương ứng trong đoạn văn."
                )
            )
            ExamSkill.LISTENING -> ExamStandardSpec(
                durationMinutes = 25,
                sectionsCount = 3,
                officialQuestionsCount = 20,
                structureSummaryVi = "3 phần nghe · 20 câu · 25 phút",
                instructionsVi = listOf(
                    "Hội thoại hằng ngày rõ ràng với tốc độ vừa phải (có thể chỉnh tốc độ nghe 0.85x–1.15x).",
                    "Tập trung nắm ý chính và chi tiết số liệu, thời gian."
                )
            )
            ExamSkill.WRITING -> ExamStandardSpec(
                durationMinutes = 30,
                sectionsCount = 2,
                officialQuestionsCount = 2,
                structureSummaryVi = "2 bài viết ngắn · 30 phút",
                instructionsVi = listOf(
                    "Gồm viết tin nhắn/email ngắn (~50 từ) và đoạn văn kể trải nghiệm (~100 từ).",
                    "Ưu tiên đúng thì động từ và câu ngắn gọn, rõ nghĩa."
                )
            )
            ExamSkill.SPEAKING -> ExamStandardSpec(
                durationMinutes = 10,
                sectionsCount = 3,
                officialQuestionsCount = 3,
                structureSummaryVi = "3 phần giao tiếp · 10 phút",
                instructionsVi = listOf(
                    "Giới thiệu bản thân, mô tả thói quen và trả lời tình huống quen thuộc.",
                    "Nói rõ chữ, tự tin và có ví dụ ngắn minh họa."
                )
            )
        }

        ExamTrack.B2_C2 -> when (skill) {
            ExamSkill.READING -> ExamStandardSpec(
                durationMinutes = 50,
                sectionsCount = 3,
                officialQuestionsCount = 30,
                structureSummaryVi = "3 bài đọc học thuật · 30 câu · 50 phút",
                instructionsVi = listOf(
                    "Văn bản nghị luận, khoa học – xã hội trình độ B2–C2 với từ vựng sắc thái cao.",
                    "Chú ý quan điểm tác giả, phép ẩn dụ và cấu trúc đảo ngữ."
                )
            )
            ExamSkill.LISTENING -> ExamStandardSpec(
                durationMinutes = 35,
                sectionsCount = 4,
                officialQuestionsCount = 30,
                structureSummaryVi = "4 phần nghe · 30 câu · 35 phút",
                instructionsVi = listOf(
                    "Phỏng vấn chuyên gia, thảo luận học thuật và bài thuyết trình tốc độ tự nhiên.",
                    "Phân biệt thái độ đồng tình, hoài nghi hay nhượng bộ của người nói."
                )
            )
            ExamSkill.WRITING -> ExamStandardSpec(
                durationMinutes = 50,
                sectionsCount = 2,
                officialQuestionsCount = 2,
                structureSummaryVi = "2 bài luận/báo cáo · 50 phút",
                instructionsVi = listOf(
                    "Viết bài luận phân tích đa chiều và báo cáo đề xuất giải pháp.",
                    "Sử dụng collocations học thuật, mệnh đề phức hợp và lập luận chặt chẽ."
                )
            )
            ExamSkill.SPEAKING -> ExamStandardSpec(
                durationMinutes = 14,
                sectionsCount = 3,
                officialQuestionsCount = 3,
                structureSummaryVi = "3 phần thảo luận · 14 phút",
                instructionsVi = listOf(
                    "Trình bày quan điểm trừu tượng, so sánh ưu/nhược điểm và phản biện sâu.",
                    "Thể hiện vốn từ C1–C2 và ngữ điệu tự nhiên."
                )
            )
        }
    }
}

data class ExamCatalogItem(
    val examKey: String,
    val track: ExamTrack,
    val skill: ExamSkill,
    val testNumber: Int,
    val title: String,
    val topicTitleVi: String,
    val descriptionVi: String,
    val spec: ExamStandardSpec
)

enum class ExamMode {
    SINGLE_TEST,
    MINI_TEST,
    FULL_TEST
}

data class ExamLaunchConfig(
    val mode: ExamMode,
    val track: ExamTrack,
    val skills: List<ExamSkill>,
    val testNumber: Int,
    val title: String,
    val examKey: String,
    val durationMinutes: Int,
    val officialQuestionsLabel: String,
    val descriptionVi: String,
    val instructionsVi: List<String>
)

data class ExamMcqQuestion(
    val id: String,
    val promptEn: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationVi: String
)

data class ExamSection(
    val id: String,
    val skill: ExamSkill,
    val titleVi: String,
    val passageOrScriptEn: String,
    val questions: List<ExamMcqQuestion> = emptyList(),
    val writingMinWords: Int = 0,
    val writingHintVi: String = "",
    val speakingCuePoints: List<String> = emptyList()
)

data class ExamPaper(
    val config: ExamLaunchConfig,
    val sections: List<ExamSection>
)

object ExamScoreFormatter {

    fun formatScore(
        track: ExamTrack,
        skill: ExamSkill?,
        isFullTest: Boolean,
        scorePercent: Int
    ): String {
        val pct = scorePercent.coerceIn(0, 100)
        return when (track) {
            ExamTrack.IELTS -> {
                val rawBand = 4.0 + (pct / 100.0) * 5.0
                val roundedBand = ((rawBand * 2.0).roundToInt() / 2.0).coerceIn(4.0, 9.0)
                "Band $roundedBand"
            }
            ExamTrack.TOEIC -> {
                if (isFullTest) {
                    val toeic = (((pct / 100.0) * 980.0 + 10.0) / 5.0).roundToInt() * 5
                    "TOEIC ${toeic.coerceIn(10, 990)}/990"
                } else if (skill == ExamSkill.READING || skill == ExamSkill.LISTENING) {
                    val partScore = (((pct / 100.0) * 490.0 + 5.0) / 5.0).roundToInt() * 5
                    "TOEIC ${partScore.coerceIn(5, 495)}/495"
                } else {
                    val scaled = ((pct / 100.0) * 200.0).roundToInt().coerceIn(0, 200)
                    "$scaled/200"
                }
            }
            ExamTrack.A1_B1 -> {
                val band = when {
                    pct >= 80 -> "B1"
                    pct >= 55 -> "A2"
                    else -> "A1"
                }
                "$pct% • $band"
            }
            ExamTrack.B2_C2 -> {
                val band = when {
                    pct >= 85 -> "C2"
                    pct >= 68 -> "C1"
                    else -> "B2"
                }
                "$pct% • $band"
            }
        }
    }
}
