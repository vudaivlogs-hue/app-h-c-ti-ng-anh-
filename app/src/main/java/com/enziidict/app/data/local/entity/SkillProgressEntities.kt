package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listening_progress")
data class ListeningProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "lesson_id")
    val lessonId: String,

    @ColumnInfo(name = "comprehension_best_score")
    val comprehensionBestScore: Int = 0,

    @ColumnInfo(name = "dictation_best_score")
    val dictationBestScore: Int = 0,

    @ColumnInfo(name = "completed_comprehension")
    val completedComprehension: Boolean = false,

    @ColumnInfo(name = "completed_dictation")
    val completedDictation: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L
)

@Entity(tableName = "grammar_progress")
data class GrammarProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "topic_id")
    val topicId: String,

    @ColumnInfo(name = "correct_count")
    val correctCount: Int = 0,

    @ColumnInfo(name = "total_exercises")
    val totalExercises: Int = 0,

    @ColumnInfo(name = "best_score_percent")
    val bestScorePercent: Int = 0,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L
)
