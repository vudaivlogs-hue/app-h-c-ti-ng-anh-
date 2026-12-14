package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "writing_submissions",
    indices = [Index(value = ["prompt_id", "updated_at"], name = "idx_writing_submissions_prompt")]
)
data class WritingSubmissionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "prompt_id")
    val promptId: String,
    @ColumnInfo(name = "level_code")
    val levelCode: String,
    @ColumnInfo(name = "prompt_title_vi")
    val promptTitleVi: String,
    @ColumnInfo(name = "user_text")
    val userText: String,
    @ColumnInfo(name = "word_count")
    val wordCount: Int,
    @ColumnInfo(name = "score_percent")
    val scorePercent: Int,
    @ColumnInfo(name = "band_label")
    val bandLabel: String,
    @ColumnInfo(name = "ai_feedback_json")
    val aiFeedbackJson: String?,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
