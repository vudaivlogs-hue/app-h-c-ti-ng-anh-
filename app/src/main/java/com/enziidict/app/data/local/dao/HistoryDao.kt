package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enziidict.app.data.local.entity.LookupHistoryEntity
import com.enziidict.app.data.local.entity.TranslationHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM lookup_history ORDER BY looked_up_at DESC LIMIT :limit")
    fun observeRecentLookups(limit: Int = 20): Flow<List<LookupHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLookup(item: LookupHistoryEntity)

    @Query("DELETE FROM lookup_history WHERE word_normalized = :wordNormalized")
    suspend fun deleteLookup(wordNormalized: String)

    @Query("DELETE FROM lookup_history")
    suspend fun clearLookups()

    @Query("SELECT * FROM translation_history ORDER BY created_at DESC LIMIT :limit")
    fun observeRecentTranslations(limit: Int = 20): Flow<List<TranslationHistoryEntity>>

    @Insert
    suspend fun insertTranslation(item: TranslationHistoryEntity): Long

    @Query("DELETE FROM translation_history WHERE id = :id")
    suspend fun deleteTranslation(id: Long)

    @Query("DELETE FROM translation_history")
    suspend fun clearTranslations()

    @Query(
        """
        DELETE FROM translation_history
        WHERE id NOT IN (
            SELECT id FROM translation_history
            ORDER BY created_at DESC
            LIMIT :keepCount
        )
        """
    )
    suspend fun trimOldTranslations(keepCount: Int = 40)
}
