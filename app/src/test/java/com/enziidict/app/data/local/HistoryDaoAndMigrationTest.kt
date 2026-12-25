package com.enziidict.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.data.local.entity.LookupHistoryEntity
import com.enziidict.app.data.local.entity.TranslationHistoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HistoryDaoAndMigrationTest {

    @Test
    fun migration8To9_preservesSkillProgressAndSupportsLookupAndTranslationHistory() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dbName = "test_migration_v8_to_v9.db"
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
                    """
                    CREATE TABLE achievements (
                        achievement_id TEXT NOT NULL,
                        unlocked_at INTEGER NOT NULL,
                        unlocked_date TEXT NOT NULL,
                        seen_by_user INTEGER NOT NULL,
                        PRIMARY KEY(achievement_id)
                    )
                    """.trimIndent()
                )
                sqlite.execSQL(
                    """
                    CREATE TABLE focus_discipline_days (
                        date_yyyy_mm_dd TEXT NOT NULL,
                        unlocked_at INTEGER NOT NULL,
                        PRIMARY KEY(date_yyyy_mm_dd)
                    )
                    """.trimIndent()
                )
                sqlite.execSQL(
                    """
                    CREATE TABLE exam_attempts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        exam_key TEXT NOT NULL,
                        exam_type TEXT NOT NULL,
                        skill TEXT NOT NULL,
                        test_number INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        correct_count INTEGER NOT NULL,
                        total_questions INTEGER NOT NULL,
                        score_percent INTEGER NOT NULL,
                        band_or_score_label TEXT NOT NULL,
                        duration_spent_sec INTEGER NOT NULL,
                        ai_feedback_summary TEXT,
                        completed_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                sqlite.execSQL("CREATE INDEX idx_exam_attempts_lookup ON exam_attempts (exam_type, skill, test_number, completed_at)")
                sqlite.execSQL("CREATE INDEX idx_exam_attempts_key ON exam_attempts (exam_key, completed_at)")
                sqlite.execSQL(
                    """
                    CREATE TABLE listening_progress (
                        lesson_id TEXT NOT NULL,
                        comprehension_best_score INTEGER NOT NULL,
                        dictation_best_score INTEGER NOT NULL,
                        completed_comprehension INTEGER NOT NULL,
                        completed_dictation INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(lesson_id)
                    )
                    """.trimIndent()
                )
                sqlite.execSQL(
                    """
                    CREATE TABLE grammar_progress (
                        topic_id TEXT NOT NULL,
                        correct_count INTEGER NOT NULL,
                        total_exercises INTEGER NOT NULL,
                        best_score_percent INTEGER NOT NULL,
                        is_completed INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(topic_id)
                    )
                    """.trimIndent()
                )
                sqlite.execSQL(
                    "INSERT INTO listening_progress VALUES ('list_1', 90, 85, 1, 1, 5000)"
                )
                sqlite.version = 8
            }

            val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .addMigrations(
                    EnziiDatabaseMigrations.MIGRATION_8_9,
                    EnziiDatabaseMigrations.MIGRATION_9_10,
                    EnziiDatabaseMigrations.MIGRATION_10_11
                )
                .allowMainThreadQueries()
                .build()

            try {
                val listening = db.skillProgressDao().observeAllListeningProgress().first()
                assertEquals(1, listening.size)
                assertEquals(90, listening.first().comprehensionBestScore)

                val historyDao = db.historyDao()
                historyDao.upsertLookup(
                    LookupHistoryEntity(
                        wordNormalized = "resilient",
                        word = "resilient",
                        entryId = 10L,
                        ipa = "/rɪˈzɪl.i.ənt/",
                        meaningPreview = "kiên cường, bền bỉ",
                        lookedUpAt = 1_000L
                    )
                )
                historyDao.upsertLookup(
                    LookupHistoryEntity(
                        wordNormalized = "ubiquitous",
                        word = "ubiquitous",
                        entryId = 11L,
                        ipa = "/juːˈbɪk.wɪ.təs/",
                        meaningPreview = "có mặt ở khắp nơi",
                        lookedUpAt = 2_000L
                    )
                )
                historyDao.upsertLookup(
                    LookupHistoryEntity(
                        wordNormalized = "resilient",
                        word = "Resilient",
                        entryId = 10L,
                        ipa = "/rɪˈzɪl.i.ənt/",
                        meaningPreview = "kiên cường, bền bỉ",
                        lookedUpAt = 3_000L
                    )
                )

                val lookups = historyDao.observeRecentLookups(20).first()
                assertEquals(listOf("resilient", "ubiquitous"), lookups.map { it.wordNormalized })
                assertEquals("Resilient", lookups.first().word)

                historyDao.deleteLookup("ubiquitous")
                assertEquals(1, historyDao.observeRecentLookups(20).first().size)
                historyDao.clearLookups()
                assertTrue(historyDao.observeRecentLookups(20).first().isEmpty())

                historyDao.insertTranslation(
                    TranslationHistoryEntity(
                        sourceText = "Good morning",
                        translatedText = "Chào buổi sáng",
                        enToVi = true,
                        isAiAnalysis = false,
                        createdAt = 100L
                    )
                )
                historyDao.insertTranslation(
                    TranslationHistoryEntity(
                        sourceText = "Tôi đang học tiếng Anh",
                        translatedText = "I am learning English",
                        enToVi = false,
                        isAiAnalysis = true,
                        createdAt = 200L
                    )
                )
                val translations = historyDao.observeRecentTranslations(20).first()
                assertEquals(2, translations.size)
                assertEquals("I am learning English", translations.first().translatedText)
                assertTrue(translations.first().isAiAnalysis)

                historyDao.trimOldTranslations(keepCount = 1)
                val trimmed = historyDao.observeRecentTranslations(20).first()
                assertEquals(1, trimmed.size)
                assertEquals("I am learning English", trimmed.first().translatedText)

                historyDao.clearTranslations()
                assertTrue(historyDao.observeRecentTranslations(20).first().isEmpty())
            } finally {
                db.close()
                dbFile.delete()
            }
        }
    }
}
