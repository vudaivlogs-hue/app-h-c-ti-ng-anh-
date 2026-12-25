package com.enziidict.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.enziidict.app.data.local.entity.AchievementEntity
import com.enziidict.app.data.local.entity.FocusDisciplineDayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY unlocked_at ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements ORDER BY unlocked_at ASC")
    suspend fun getAll(): List<AchievementEntity>

    @Query("SELECT * FROM achievements WHERE seen_by_user = 0 ORDER BY unlocked_at ASC LIMIT 1")
    fun observeFirstUnseen(): Flow<AchievementEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(items: List<AchievementEntity>)

    @Query("UPDATE achievements SET seen_by_user = 1 WHERE achievement_id = :achievementId")
    suspend fun markSeen(achievementId: String)

    @Query("UPDATE achievements SET seen_by_user = 1 WHERE seen_by_user = 0")
    suspend fun markAllSeen()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFocusDisciplineDay(day: FocusDisciplineDayEntity)

    @Query("SELECT * FROM focus_discipline_days ORDER BY date_yyyy_mm_dd ASC")
    suspend fun getAllFocusDisciplineDays(): List<FocusDisciplineDayEntity>

    @Query("SELECT COUNT(*) FROM focus_discipline_days")
    suspend fun getFocusDisciplineDaysCount(): Int

    @Query("SELECT COUNT(*) FROM focus_discipline_days")
    fun observeFocusDisciplineDaysCount(): Flow<Int>
}
