package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lookup_history",
    indices = [Index(value = ["looked_up_at"], name = "idx_lookup_history_time")]
)
data class LookupHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "word_normalized")
    val wordNormalized: String,
    @ColumnInfo(name = "word")
    val word: String,
    @ColumnInfo(name = "entry_id")
    val entryId: Long?,
    @ColumnInfo(name = "ipa")
    val ipa: String,
    @ColumnInfo(name = "meaning_preview")
    val meaningPreview: String,
    @ColumnInfo(name = "looked_up_at")
    val lookedUpAt: Long
)
