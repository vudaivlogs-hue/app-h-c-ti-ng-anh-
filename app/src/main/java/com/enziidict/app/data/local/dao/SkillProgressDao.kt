package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillProgressDao {

    @Query("SELECT * FROM listening_progress")
    fun observeAllListeningProgress(): Flow<List<ListeningProgressEntity>>

    @Query("SELECT * FROM listening_progress")
    suspend fun getAllListeningProgress(): List<ListeningProgressEntity>

    @Query("SELECT * FROM listening_progress WHERE lesson_id = :lessonId LIMIT 1")
    suspend fun getListeningProgress(lessonId: String): ListeningProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertListeningProgress(entity: ListeningProgressEntity)

    @Query("SELECT * FROM grammar_progress")
    fun observeAllGrammarProgress(): Flow<List<GrammarProgressEntity>>

    @Query("SELECT * FROM grammar_progress")
    suspend fun getAllGrammarProgress(): List<GrammarProgressEntity>

    @Query("SELECT * FROM grammar_progress WHERE topic_id = :topicId LIMIT 1")
    suspend fun getGrammarProgress(topicId: String): GrammarProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrammarProgress(entity: GrammarProgressEntity)
}
