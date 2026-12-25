package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mistake_items",
    indices = [
        Index(value = ["mistake_key"], unique = true, name = "idx_mistake_items_key"),
        Index(value = ["is_resolved", "updated_at"], name = "idx_mistake_items_status")
    ]
)
data class MistakeItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "mistake_key")
    val mistakeKey: String,
    @ColumnInfo(name = "source_skill")
    val sourceSkill: String,
    @ColumnInfo(name = "prompt_text")
    val promptText: String,
    @ColumnInfo(name = "expected_answer")
    val expectedAnswer: String,
    @ColumnInfo(name = "user_answer")
    val userAnswer: String,
    @ColumnInfo(name = "explanation_vi")
    val explanationVi: String,
    @ColumnInfo(name = "wrong_count")
    val wrongCount: Int,
    @ColumnInfo(name = "consecutive_correct")
    val consecutiveCorrect: Int,
    @ColumnInfo(name = "is_resolved")
    val isResolved: Boolean,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
