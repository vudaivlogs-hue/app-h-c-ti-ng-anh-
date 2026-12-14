package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "translation_history",
    indices = [Index(value = ["created_at"], name = "idx_translation_history_time")]
)
data class TranslationHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "source_text")
    val sourceText: String,
    @ColumnInfo(name = "translated_text")
    val translatedText: String,
    @ColumnInfo(name = "en_to_vi")
    val enToVi: Boolean,
    @ColumnInfo(name = "is_ai_analysis")
    val isAiAnalysis: Boolean,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)
