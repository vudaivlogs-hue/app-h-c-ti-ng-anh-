package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exam_attempts",
    indices = [
        Index(
            value = ["exam_type", "skill", "test_number", "completed_at"],
            name = "idx_exam_attempts_lookup"
        ),
        Index(
            value = ["exam_key", "completed_at"],
            name = "idx_exam_attempts_key"
        )
    ]
)
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "exam_key")
    val examKey: String,
    @ColumnInfo(name = "exam_type")
    val examType: String,
    @ColumnInfo(name = "skill")
    val skill: String,
    @ColumnInfo(name = "test_number")
    val testNumber: Int,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "correct_count")
    val correctCount: Int,
    @ColumnInfo(name = "total_questions")
    val totalQuestions: Int,
    @ColumnInfo(name = "score_percent")
    val scorePercent: Int,
    @ColumnInfo(name = "band_or_score_label")
    val bandOrScoreLabel: String,
    @ColumnInfo(name = "duration_spent_sec")
    val durationSpentSec: Int,
    @ColumnInfo(name = "ai_feedback_summary")
    val aiFeedbackSummary: String?,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long
)
