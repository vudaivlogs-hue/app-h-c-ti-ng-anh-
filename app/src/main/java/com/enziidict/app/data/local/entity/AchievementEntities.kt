package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey
    @ColumnInfo(name = "achievement_id")
    val achievementId: String,
    @ColumnInfo(name = "unlocked_at")
    val unlockedAt: Long,
    @ColumnInfo(name = "unlocked_date")
    val unlockedDate: String,
    @ColumnInfo(name = "seen_by_user")
    val seenByUser: Boolean
)

@Entity(tableName = "focus_discipline_days")
data class FocusDisciplineDayEntity(
    @PrimaryKey
    @ColumnInfo(name = "date_yyyy_mm_dd")
    val dateYyyyMmDd: String,
    @ColumnInfo(name = "unlocked_at")
    val unlockedAt: Long
)
