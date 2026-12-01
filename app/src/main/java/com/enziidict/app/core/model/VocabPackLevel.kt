package com.enziidict.app.core.model

enum class VocabPackLevel(
    val code: String,
    val labelVi: String,
    val groupTitleVi: String,
    val isExamTrack: Boolean,
    val isHighLevel: Boolean,
    val sortOrder: Int
) {
    A1("A1", "A1", "Cơ bản (A1)", isExamTrack = false, isHighLevel = false, sortOrder = 1),
    A2("A2", "A2", "Sơ trung cấp (A2)", isExamTrack = false, isHighLevel = false, sortOrder = 2),
    B1("B1", "B1", "Trung cấp (B1)", isExamTrack = false, isHighLevel = false, sortOrder = 3),
    B2("B2", "B2", "Trung cao cấp (B2)", isExamTrack = false, isHighLevel = true, sortOrder = 4),
    C1("C1", "C1", "Cao cấp (C1)", isExamTrack = false, isHighLevel = true, sortOrder = 5),
    C2("C2", "C2", "Tinh thông (C2)", isExamTrack = false, isHighLevel = true, sortOrder = 6),
    IELTS("IELTS", "IELTS", "Luyện thi IELTS", isExamTrack = true, isHighLevel = true, sortOrder = 7),
    TOEIC("TOEIC", "TOEIC", "Luyện thi TOEIC", isExamTrack = true, isHighLevel = true, sortOrder = 8);

    companion object {
        fun fromCode(raw: String?): VocabPackLevel? {
            val normalized = raw?.trim()?.uppercase() ?: return null
            return entries.firstOrNull { it.code == normalized }
        }

        fun isHighLevelCode(raw: String?): Boolean {
            return fromCode(raw)?.isHighLevel == true
        }

        fun sortOrderOf(raw: String?): Int {
            return fromCode(raw)?.sortOrder ?: 99
        }
    }
}
