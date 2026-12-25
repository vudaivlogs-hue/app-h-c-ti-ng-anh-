package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.enziidict.app.data.local.entity.WritingSubmissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WritingDao {
    @Query("SELECT * FROM writing_submissions ORDER BY updated_at DESC")
    fun observeAllSubmissions(): Flow<List<WritingSubmissionEntity>>

    @Query("SELECT * FROM writing_submissions WHERE prompt_id = :promptId ORDER BY updated_at DESC LIMIT 10")
    fun observeSubmissionsForPrompt(promptId: String): Flow<List<WritingSubmissionEntity>>

    @Insert
    suspend fun insertSubmission(entity: WritingSubmissionEntity): Long

    @Query("SELECT * FROM writing_submissions ORDER BY updated_at DESC")
    suspend fun getAllSubmissions(): List<WritingSubmissionEntity>

    @Query("DELETE FROM writing_submissions")
    suspend fun deleteAllSubmissions()

    @Query("DELETE FROM writing_submissions WHERE id = :id")
    suspend fun deleteSubmission(id: Long)
}
