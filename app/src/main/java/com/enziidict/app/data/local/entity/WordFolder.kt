package com.enziidict.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "word_folders",
    indices = [
        Index(name = "idx_word_folders_name_unique", value = ["name"], unique = true),
        Index(name = "idx_word_folders_topic_key", value = ["topic_key"], unique = true)
    ]
)
data class WordFolder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "icon_name")
    val iconName: String,
    @ColumnInfo(name = "color_hex")
    val colorHex: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "is_built_in")
    val isBuiltIn: Boolean = false,
    @ColumnInfo(name = "cefr_level")
    val cefrLevel: String? = null,
    @ColumnInfo(name = "topic_key")
    val topicKey: String? = null
)
