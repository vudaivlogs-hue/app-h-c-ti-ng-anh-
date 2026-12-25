package com.enziidict.app.feature.writing

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.data.local.EnziiDatabaseMigrations
import com.enziidict.app.data.local.entity.WritingSubmissionEntity
import com.enziidict.app.feature.listening.ListeningRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WritingModuleAndMigrationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun writingPromptsAsset_containsTwoPromptsForEachOfEightLevels() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val prompts = WritingRepository(context, json).getPrompts()
            assertEquals(16, prompts.size)
            assertEquals(16, prompts.map { it.id }.toSet().size)

            VocabPackLevel.entries.forEach { level ->
                val forLevel = prompts.filter { it.resolvedLevel == level }
                assertEquals("Expected 2 writing prompts for ${level.code}", 2, forLevel.size)
            }

            prompts.forEach { prompt ->
                assertTrue("Prompt ${prompt.id} must have minWords > 0", prompt.minWords > 0)
                assertTrue("Prompt ${prompt.id} must have promptEn", prompt.promptEn.isNotBlank())
                assertTrue("Prompt ${prompt.id} must have promptVi", prompt.promptVi.isNotBlank())
                assertTrue("Prompt ${prompt.id} must have outlineVi", prompt.outlineVi.isNotEmpty())
                assertTrue("Prompt ${prompt.id} must have keywordsEn", prompt.keywordsEn.isNotEmpty())
                assertTrue("Prompt ${prompt.id} must have sampleAnswerEn", prompt.sampleAnswerEn.isNotBlank())
            }

            assertEquals(ExamTrack.A1_B1, prompts.first { it.resolvedLevel == VocabPackLevel.A1 }.toExamTrack())
            assertEquals(ExamTrack.B2_C2, prompts.first { it.resolvedLevel == VocabPackLevel.C1 }.toExamTrack())
            assertEquals(ExamTrack.IELTS, prompts.first { it.resolvedLevel == VocabPackLevel.IELTS }.toExamTrack())
            assertEquals(ExamTrack.TOEIC, prompts.first { it.resolvedLevel == VocabPackLevel.TOEIC }.toExamTrack())
        }
    }

    @Test
    fun listeningLessonsAsset_containsTwoLessonsForEachOfEightLevels() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val lessons = ListeningRepository(context, json).getLessons()
            assertEquals(16, lessons.size)
            assertEquals(16, lessons.map { it.id }.toSet().size)

            VocabPackLevel.entries.forEach { level ->
                val forLevel = lessons.filter { it.resolvedLevel == level }
                assertEquals("Expected 2 listening lessons for ${level.code}", 2, forLevel.size)
            }
        }
    }

    @Test
    fun writingTextHelper_countsWordsAndAppendsPhrasesCleanly() {
        assertEquals(0, WritingTextHelper.countWords(""))
        assertEquals(0, WritingTextHelper.countWords("   \n\t  "))
        assertEquals(1, WritingTextHelper.countWords("Hello"))
        assertEquals(5, WritingTextHelper.countWords("  I like   learning\nEnglish  daily. "))

        assertEquals("for example", WritingTextHelper.appendPhrase("", "  for example  "))
        assertEquals("First, in my opinion", WritingTextHelper.appendPhrase("First,", "in my opinion"))
        assertEquals("First, in my opinion", WritingTextHelper.appendPhrase("First, ", "in my opinion"))
    }

    @Test
    fun migration9To10_createsWritingSubmissionsAndSupportsDaoCrud() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dbName = "test_migration_v9_to_v10.db"
            val dbFile = context.getDatabasePath(dbName)
            dbFile.parentFile?.mkdirs()
            if (dbFile.exists()) dbFile.delete()

            val rawDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            rawDb.use { sqlite ->
                createV9Schema(sqlite)
                sqlite.version = 9
            }

            val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .addMigrations(EnziiDatabaseMigrations.MIGRATION_9_10,
                    EnziiDatabaseMigrations.MIGRATION_10_11)
                .allowMainThreadQueries()
                .build()

            try {
                val dao = db.writingDao()
                val firstId = dao.insertSubmission(
                    WritingSubmissionEntity(
                        promptId = "write_a1_introduce_self",
                        levelCode = "A1",
                        promptTitleVi = "Giới thiệu bản thân",
                        userText = "Hello! My name is An and I live in Hue.",
                        wordCount = 10,
                        scorePercent = 82,
                        bandLabel = "B1",
                        aiFeedbackJson = null,
                        updatedAt = 1_000L
                    )
                )
                val secondId = dao.insertSubmission(
                    WritingSubmissionEntity(
                        promptId = "write_ielts_task2_public_health",
                        levelCode = "IELTS",
                        promptTitleVi = "Thuế đồ uống có đường & Sức khỏe",
                        userText = "Taxing sugary beverages reduces consumption effectively.",
                        wordCount = 6,
                        scorePercent = 0,
                        bandLabel = "Bản nháp",
                        aiFeedbackJson = null,
                        updatedAt = 2_000L
                    )
                )

                val all = dao.observeAllSubmissions().first()
                assertEquals(2, all.size)
                assertEquals(secondId, all.first().id)

                val a1List = dao.observeSubmissionsForPrompt("write_a1_introduce_self").first()
                assertEquals(1, a1List.size)
                assertEquals(firstId, a1List.first().id)
                assertEquals(82, a1List.first().scorePercent)

                dao.deleteSubmission(firstId)
                assertTrue(dao.observeSubmissionsForPrompt("write_a1_introduce_self").first().isEmpty())
                assertEquals(1, dao.observeAllSubmissions().first().size)
            } finally {
                db.close()
                dbFile.delete()
            }
        }
    }

    private fun createV9Schema(sqlite: SQLiteDatabase) {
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
            """
            CREATE TABLE lookup_history (
                word_normalized TEXT NOT NULL,
                word TEXT NOT NULL,
                entry_id INTEGER,
                ipa TEXT NOT NULL,
                meaning_preview TEXT NOT NULL,
                looked_up_at INTEGER NOT NULL,
                PRIMARY KEY(word_normalized)
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX idx_lookup_history_time ON lookup_history (looked_up_at)")
        sqlite.execSQL(
            """
            CREATE TABLE translation_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                source_text TEXT NOT NULL,
                translated_text TEXT NOT NULL,
                en_to_vi INTEGER NOT NULL,
                is_ai_analysis INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        sqlite.execSQL("CREATE INDEX idx_translation_history_time ON translation_history (created_at)")
    }
}
