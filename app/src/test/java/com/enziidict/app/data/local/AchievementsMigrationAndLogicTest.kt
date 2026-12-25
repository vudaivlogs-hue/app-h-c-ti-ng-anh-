package com.enziidict.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.database.AchievementRepository
import com.enziidict.app.core.database.FocusLockRepository
import com.enziidict.app.core.model.AchievementCatalog
import com.enziidict.app.core.model.AchievementEvaluator
import com.enziidict.app.core.model.AchievementMetricsSnapshot
import com.enziidict.app.data.local.entity.DailyStudyLog
import com.enziidict.app.data.local.entity.FocusLockConfig
import com.enziidict.app.data.local.entity.LockedAppEntity
import com.enziidict.app.data.local.entity.UserStreakState
import com.enziidict.app.feature.progress.ProgressCardBitmapRenderer
import com.enziidict.app.feature.progress.ShareProgressCardData
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AchievementsMigrationAndLogicTest {

    @Test
    fun achievementEvaluator_unlocksExpectedMilestonesAcrossAllFourGroups() {
        val emptySnapshot = AchievementMetricsSnapshot(
            bestStreak = 0,
            learnedWordsCount = 0,
            completedTopicsCount = 0,
            advancedLevelsStudiedCount = 0,
            focusDisciplineDaysCount = 0
        )
        assertTrue(AchievementEvaluator.evaluateUnlockedIds(emptySnapshot).isEmpty())

        val midSnapshot = AchievementMetricsSnapshot(
            bestStreak = 7,
            learnedWordsCount = 105,
            completedTopicsCount = 1,
            advancedLevelsStudiedCount = 1,
            focusDisciplineDaysCount = 1
        )
        val midUnlocked = AchievementEvaluator.evaluateUnlockedIds(midSnapshot)
        assertTrue(AchievementCatalog.STREAK_3 in midUnlocked)
        assertTrue(AchievementCatalog.STREAK_7 in midUnlocked)
        assertFalse(AchievementCatalog.STREAK_14 in midUnlocked)
        assertTrue(AchievementCatalog.VOCAB_25 in midUnlocked)
        assertTrue(AchievementCatalog.VOCAB_100 in midUnlocked)
        assertFalse(AchievementCatalog.VOCAB_300 in midUnlocked)
        assertTrue(AchievementCatalog.TOPIC_COMPLETED_1 in midUnlocked)
        assertTrue(AchievementCatalog.ADVANCED_LEVEL_UNLOCKED in midUnlocked)
        assertTrue(AchievementCatalog.FOCUS_DISCIPLINE_1 in midUnlocked)
        assertFalse(AchievementCatalog.FOCUS_DISCIPLINE_7 in midUnlocked)

        val fullSnapshot = AchievementMetricsSnapshot(
            bestStreak = 30,
            learnedWordsCount = 320,
            completedTopicsCount = 2,
            advancedLevelsStudiedCount = 3,
            focusDisciplineDaysCount = 7
        )
        val fullUnlocked = AchievementEvaluator.evaluateUnlockedIds(fullSnapshot)
        assertEquals(AchievementCatalog.ALL.size, fullUnlocked.size)
    }

    @Test
    fun migration5To6_preservesUserDataAndSupportsAchievementsRepository() {
        runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_v5_to_v6.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        rawDb.use { sqlite ->
            sqlite.execSQL(
                """
                CREATE TABLE dictionary_entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    word TEXT NOT NULL,
                    word_normalized TEXT NOT NULL COLLATE NOCASE,
                    ipa_uk TEXT NOT NULL,
                    ipa_us TEXT NOT NULL,
                    pos TEXT NOT NULL,
                    meaning_vi TEXT NOT NULL,
                    examples_json TEXT NOT NULL,
                    synonyms_json TEXT NOT NULL,
                    collocations_json TEXT NOT NULL,
                    cefr_level TEXT,
                    frequency_rank INTEGER NOT NULL
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE INDEX idx_dict_word_prefix ON dictionary_entries (word_normalized, frequency_rank)")
            sqlite.execSQL("CREATE INDEX idx_dict_exact_word_pos ON dictionary_entries (word_normalized, pos)")
            sqlite.execSQL("CREATE INDEX idx_dict_cefr_pos ON dictionary_entries (cefr_level, pos, frequency_rank)")
            sqlite.execSQL(
                """
                CREATE VIRTUAL TABLE dictionary_fts USING FTS4(
                    word TEXT NOT NULL,
                    meaning_vi TEXT NOT NULL,
                    collocations_json TEXT NOT NULL,
                    synonyms_json TEXT NOT NULL,
                    tokenize=unicode61 `remove_diacritics=1`,
                    content=`dictionary_entries`
                )
                """.trimIndent()
            )
            sqlite.execSQL(
                """
                CREATE TABLE word_folders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    icon_name TEXT NOT NULL,
                    color_hex TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    is_built_in INTEGER NOT NULL,
                    cefr_level TEXT,
                    topic_key TEXT
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE UNIQUE INDEX idx_word_folders_name_unique ON word_folders (name)")
            sqlite.execSQL("CREATE UNIQUE INDEX idx_word_folders_topic_key ON word_folders (topic_key)")

            sqlite.execSQL(
                """
                CREATE TABLE saved_words (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    entry_id INTEGER NOT NULL,
                    folder_id INTEGER NOT NULL,
                    folder_name TEXT NOT NULL,
                    ease_factor REAL NOT NULL,
                    interval_days INTEGER NOT NULL,
                    repetitions INTEGER NOT NULL,
                    lapses INTEGER NOT NULL,
                    state TEXT NOT NULL,
                    next_review_at INTEGER NOT NULL,
                    last_reviewed_at INTEGER,
                    created_at INTEGER NOT NULL,
                    FOREIGN KEY(entry_id) REFERENCES dictionary_entries(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                    FOREIGN KEY(folder_id) REFERENCES word_folders(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE UNIQUE INDEX idx_saved_words_unique_entry_folder_id ON saved_words (folder_id, entry_id)")
            sqlite.execSQL("CREATE INDEX idx_saved_words_due_queue ON saved_words (folder_id, next_review_at)")
            sqlite.execSQL("CREATE INDEX idx_saved_words_entry_id ON saved_words (entry_id)")

            sqlite.execSQL(
                """
                CREATE TABLE speaking_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    topic TEXT NOT NULL,
                    voice_name TEXT NOT NULL,
                    mode TEXT NOT NULL,
                    started_at INTEGER NOT NULL,
                    ended_at INTEGER,
                    duration_sec INTEGER NOT NULL,
                    correction_suggestions_json TEXT
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE INDEX idx_speaking_sessions_time ON speaking_sessions (started_at)")
            sqlite.execSQL(
                """
                CREATE TABLE speaking_messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    session_id INTEGER NOT NULL,
                    speaker TEXT NOT NULL,
                    transcript TEXT NOT NULL,
                    suggestion_note TEXT,
                    created_at INTEGER NOT NULL,
                    FOREIGN KEY(session_id) REFERENCES speaking_sessions(id) ON UPDATE NO ACTION ON DELETE CASCADE
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE INDEX idx_speaking_messages_session ON speaking_messages (session_id, created_at)")
            sqlite.execSQL(
                """
                CREATE TABLE bilingual_articles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title_en TEXT NOT NULL,
                    title_vi TEXT NOT NULL,
                    cefr_level TEXT NOT NULL,
                    category TEXT NOT NULL,
                    paragraphs_json TEXT NOT NULL,
                    read_progress REAL NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE INDEX idx_articles_level ON bilingual_articles (cefr_level, updated_at)")
            sqlite.execSQL(
                """
                CREATE TABLE daily_study_logs (
                    date_yyyy_mm_dd TEXT NOT NULL,
                    words_reviewed INTEGER NOT NULL,
                    words_learned INTEGER NOT NULL,
                    speaking_minutes INTEGER NOT NULL,
                    shadowing_count INTEGER NOT NULL,
                    xp_earned INTEGER NOT NULL,
                    goal_completed INTEGER NOT NULL,
                    PRIMARY KEY(date_yyyy_mm_dd)
                )
                """.trimIndent()
            )
            sqlite.execSQL(
                """
                CREATE TABLE user_streak_state (
                    id INTEGER NOT NULL,
                    current_streak INTEGER NOT NULL,
                    longest_streak INTEGER NOT NULL,
                    freeze_count INTEGER NOT NULL,
                    last_active_date TEXT,
                    daily_xp_goal INTEGER NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
            )
            sqlite.execSQL(
                """
                CREATE TABLE focus_lock_config (
                    id INTEGER NOT NULL,
                    is_enabled INTEGER NOT NULL,
                    required_study_minutes INTEGER NOT NULL,
                    required_knowledge_count INTEGER NOT NULL,
                    require_both INTEGER NOT NULL,
                    emergency_unlock_duration_minutes INTEGER NOT NULL,
                    max_emergency_unlocks_per_day INTEGER NOT NULL,
                    emergency_unlocked_until_millis INTEGER NOT NULL,
                    emergency_used_count_today INTEGER NOT NULL,
                    emergency_usage_date TEXT NOT NULL,
                    PRIMARY KEY(id)
                )
                """.trimIndent()
            )
            sqlite.execSQL(
                """
                CREATE TABLE locked_apps (
                    package_name TEXT NOT NULL,
                    app_label TEXT NOT NULL,
                    added_at INTEGER NOT NULL,
                    PRIMARY KEY(package_name)
                )
                """.trimIndent()
            )

            sqlite.execSQL(
                "INSERT INTO dictionary_entries (id, word, word_normalized, ipa_uk, ipa_us, pos, meaning_vi, examples_json, synonyms_json, collocations_json, cefr_level, frequency_rank) " +
                    "VALUES (1, 'ephemeral', 'ephemeral', '/ɪˈfem.ər.əl/', '/ɪˈfem.ər.əl/', 'adjective', 'ngắn ngủi', '[]', '[]', '[]', 'IELTS', 300)"
            )
            sqlite.execSQL(
                "INSERT INTO word_folders (id, name, icon_name, color_hex, created_at, is_built_in, cefr_level, topic_key) " +
                    "VALUES (1, 'IELTS Core', 'school', '#0D9488', 1000, 1, 'IELTS', 'ielts_core')"
            )
            sqlite.execSQL(
                "INSERT INTO saved_words (id, entry_id, folder_id, folder_name, ease_factor, interval_days, repetitions, lapses, state, next_review_at, last_reviewed_at, created_at) " +
                    "VALUES (1, 1, 1, 'IELTS Core', 2.5, 3, 2, 0, 'REVIEW', 9999999999999, 5000, 1000)"
            )
            sqlite.execSQL(
                "INSERT INTO user_streak_state (id, current_streak, longest_streak, freeze_count, last_active_date, daily_xp_goal) " +
                    "VALUES (1, 3, 3, 1, '2026-12-01', 50)"
            )
            sqlite.version = 5
        }

        val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .addMigrations(
                EnziiDatabaseMigrations.MIGRATION_5_6,
                EnziiDatabaseMigrations.MIGRATION_6_7,
                EnziiDatabaseMigrations.MIGRATION_7_8,
                EnziiDatabaseMigrations.MIGRATION_8_9,
                EnziiDatabaseMigrations.MIGRATION_9_10,
                    EnziiDatabaseMigrations.MIGRATION_10_11
            )
            .allowMainThreadQueries()
            .build()

        try {
            val today = LocalDate.of(2026, 12, 1)
            val streak = db.studyProgressDao().getStreakState()!!
            assertEquals(3, streak.currentStreak)

            // Enable Focus Lock and fulfill today's study goal to test Focus discipline tracking
            db.focusLockDao().upsertConfig(
                FocusLockConfig.default().copy(
                    isEnabled = true,
                    requiredStudyMinutes = 5,
                    requiredKnowledgeCount = 5,
                    requireBoth = false
                )
            )
            db.focusLockDao().upsertLockedApp(LockedAppEntity("com.example.social", "Social", 1000L))
            db.studyProgressDao().upsertLog(
                DailyStudyLog(
                    dateYyyyMmDd = today.toString(),
                    wordsReviewed = 10,
                    wordsLearned = 2,
                    speakingMinutes = 2,
                    shadowingCount = 1,
                    xpEarned = 60,
                    goalCompleted = true
                )
            )

            val focusRepo = FocusLockRepository(db.focusLockDao(), db.studyProgressDao())
            val achRepo = AchievementRepository(
                achievementDao = db.achievementDao(),
                studyProgressDao = db.studyProgressDao(),
                savedWordDao = db.savedWordDao(),
                wordFolderDao = db.wordFolderDao(),
                focusLockRepository = focusRepo
            )

            val unlocked = achRepo.evaluateAndUnlockMilestones(today).map { it.id }.toSet()
            assertTrue(AchievementCatalog.STREAK_3 in unlocked)
            assertTrue(AchievementCatalog.TOPIC_COMPLETED_1 in unlocked)
            assertTrue(AchievementCatalog.ADVANCED_LEVEL_UNLOCKED in unlocked)
            assertTrue(AchievementCatalog.FOCUS_DISCIPLINE_1 in unlocked)

            // Evaluating again on the same day should be idempotent and not duplicate focus day
            assertTrue(achRepo.evaluateAndUnlockMilestones(today).isEmpty())
            assertEquals(1, db.achievementDao().getFocusDisciplineDaysCount())

            // Celebration queue surfaces first unseen milestone and clears when marked seen
            val celebration = achRepo.observePendingCelebration(today).first()
            assertNotNull(celebration)
            achRepo.markCelebrationSeen(celebration!!.definition.id)
            val nextOrRemaining = achRepo.observePendingCelebration(today).first()
            assertTrue(nextOrRemaining == null || nextOrRemaining.definition.id != celebration.definition.id)

            db.achievementDao().markAllSeen()
            assertNull(achRepo.observePendingCelebration(today).first())

            // Streak state & logs untouched across migration
            val streakAfter = db.studyProgressDao().getStreakState()!!
            assertEquals(UserStreakState.SINGLETON_ID, streakAfter.id)
        } finally {
            db.close()
            dbFile.delete()
        }
        }
    }

    @Test
    fun progressCardBitmapRenderer_rendersAndWritesPngSafely() {
        runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val data = ShareProgressCardData(
            headlineVi = "Chúc mừng đạt cột mốc mới!",
            subtitleVi = "Giữ lửa chuỗi ngày học liên tục 7 ngày.",
            badgeTitleVi = "Tuần lễ vàng",
            streakDays = 7,
            learnedWordsCount = 120,
            totalXp = 850,
            unlockedBadgesCount = 4,
            totalBadgesCount = AchievementCatalog.ALL.size,
            dateLabel = "2026-12-01"
        )

        val bitmap = ProgressCardBitmapRenderer.renderBitmap(context, data)
        try {
            assertEquals(1080, bitmap.width)
            assertEquals(1350, bitmap.height)
            assertFalse(bitmap.isRecycled)
        } finally {
            bitmap.recycle()
        }

        val fileResult = ProgressCardBitmapRenderer.renderAndWriteCacheFile(context, data)
        assertTrue(fileResult.isSuccess)
        val file = fileResult.getOrThrow()
        assertTrue(file.exists())
        assertTrue(file.length() > 1_000L)
        file.delete()
        }
    }
}
