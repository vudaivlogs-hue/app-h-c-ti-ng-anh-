package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enziidict.app.data.local.entity.MistakeItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistake_items WHERE is_resolved = 0 ORDER BY updated_at DESC")
    fun observeActiveMistakes(): Flow<List<MistakeItemEntity>>

    @Query("SELECT COUNT(*) FROM mistake_items WHERE is_resolved = 0")
    fun observeActiveCount(): Flow<Int>

    @Query("SELECT * FROM mistake_items ORDER BY updated_at DESC")
    suspend fun getAllSnapshot(): List<MistakeItemEntity>

    @Query("SELECT * FROM mistake_items WHERE mistake_key = :key LIMIT 1")
    suspend fun getByKey(key: String): MistakeItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MistakeItemEntity): Long

    @Query("DELETE FROM mistake_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM mistake_items")
    suspend fun deleteAll()
}
