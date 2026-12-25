package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExamAttemptDao {

    @Query("SELECT * FROM exam_attempts ORDER BY completed_at DESC")
    fun observeAllAttempts(): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts ORDER BY completed_at DESC")
    suspend fun getAllAttempts(): List<ExamAttemptEntity>

    @Query("DELETE FROM exam_attempts")
    suspend fun deleteAllAttempts()

    @Query("SELECT * FROM exam_attempts WHERE exam_type = :examType AND skill = :skill ORDER BY completed_at DESC")
    fun observeByTypeAndSkill(examType: String, skill: String): Flow<List<ExamAttemptEntity>>

    @Query("SELECT * FROM exam_attempts WHERE exam_key = :examKey ORDER BY completed_at DESC LIMIT 1")
    suspend fun getLatestByKey(examKey: String): ExamAttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ExamAttemptEntity): Long
}
