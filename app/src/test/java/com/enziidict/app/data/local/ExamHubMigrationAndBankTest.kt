package com.enziidict.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.model.ExamMode
import com.enziidict.app.core.model.ExamScoreFormatter
import com.enziidict.app.core.model.ExamSkill
import com.enziidict.app.core.model.ExamStandards
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.network.ExamAiGradeOutcome
import com.enziidict.app.core.network.GeminiExamGraderService
import com.enziidict.app.core.network.GeminiHttpExecutor
import com.enziidict.app.core.network.HttpPostResponse
import com.enziidict.app.data.local.entity.ExamAttemptEntity
import com.enziidict.app.feature.exam.ExamBankGenerator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExamHubMigrationAndBankTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun examBankGenerator_builds50TestsPerSkillAndInternationalDurations() {
        assertEquals(60, ExamStandards.specFor(ExamTrack.IELTS, ExamSkill.READING).durationMinutes)
        assertEquals(30, ExamStandards.specFor(ExamTrack.IELTS, ExamSkill.LISTENING).durationMinutes)
        assertEquals(60, ExamStandards.specFor(ExamTrack.IELTS, ExamSkill.WRITING).durationMinutes)
        assertEquals(12, ExamStandards.specFor(ExamTrack.IELTS, ExamSkill.SPEAKING).durationMinutes)

        assertEquals(45, ExamStandards.specFor(ExamTrack.TOEIC, ExamSkill.LISTENING).durationMinutes)
        assertEquals(75, ExamStandards.specFor(ExamTrack.TOEIC, ExamSkill.READING).durationMinutes)

        for (track in ExamTrack.entries) {
            for (skill in ExamSkill.entries) {
                val catalog = ExamBankGenerator.buildCatalog(track, skill)
                assertEquals(50, catalog.size)
                assertEquals("Test 01", catalog.first().title)
                assertEquals("Test 50", catalog.last().title)

                val samplePaper = ExamBankGenerator.buildExamPaper(
                    ExamBankGenerator.buildSingleTestLaunch(catalog.first())
                )
                assertTrue(samplePaper.sections.isNotEmpty())
                if (skill == ExamSkill.READING || skill == ExamSkill.LISTENING) {
                    assertTrue(samplePaper.sections.all { it.questions.size == 4 })
                }
            }
        }

        val fullIelts = ExamBankGenerator.buildFullTestLaunch(
            track = ExamTrack.IELTS,
            selectedSkills = ExamSkill.entries,
            testNumber = 3
        )
        assertEquals(ExamMode.FULL_TEST, fullIelts.mode)
        assertEquals(4, fullIelts.skills.size)
        assertEquals(162, fullIelts.durationMinutes)
        val fullPaper = ExamBankGenerator.buildExamPaper(fullIelts)
        assertEquals(4, fullPaper.sections.map { it.skill }.distinct().size)

        val mini = ExamBankGenerator.buildMiniTestLaunch(
            track = ExamTrack.TOEIC,
            skill = ExamSkill.READING,
            randomSeedTestNumber = 12
        )
        assertEquals(ExamMode.MINI_TEST, mini.mode)
        assertEquals(10, mini.durationMinutes)
    }

    @Test
    fun scoreFormatter_formatsBandToeicAndCefrAppropriately() {
        assertTrue(ExamScoreFormatter.formatScore(ExamTrack.IELTS, ExamSkill.READING, false, 80).startsWith("Band "))
        assertTrue(ExamScoreFormatter.formatScore(ExamTrack.TOEIC, null, true, 85).endsWith("/990"))
        assertTrue(ExamScoreFormatter.formatScore(ExamTrack.TOEIC, ExamSkill.LISTENING, false, 80).endsWith("/495"))
        assertTrue(ExamScoreFormatter.formatScore(ExamTrack.A1_B1, ExamSkill.READING, false, 84).contains("B1"))
        assertTrue(ExamScoreFormatter.formatScore(ExamTrack.B2_C2, ExamSkill.WRITING, false, 72).contains("C1"))
    }

    @Test
    fun geminiExamGrader_parsesAiJsonAndSupportsOfflineFallback() {
        runBlocking {
            val emptyKeyOutcome = GeminiExamGraderService(
                json = json,
                httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(500, "") }
            ).evaluateProductiveSubmission(
                track = ExamTrack.IELTS,
                skill = ExamSkill.WRITING,
                promptSummary = "Discuss green cities",
                userResponse = "However, smart public transit reduces urban emissions significantly because fewer private cars enter downtown zones.",
                targetMinWords = 150,
                apiKey = "",
                model = "gemini-2.5-flash"
            )
            assertTrue(emptyKeyOutcome is ExamAiGradeOutcome.OfflineFallback)
            assertTrue((emptyKeyOutcome as ExamAiGradeOutcome.OfflineFallback).localFeedback.scorePercent > 0)

            val aiPayload = """
                {
                  "score_percent": 78,
                  "band_label": "Band 7.5",
                  "strengths_vi": ["Lập luận mạch lạc và từ nối tự nhiên."],
                  "improvements_vi": ["Đa dạng hóa cấu trúc câu bị động."],
                  "sample_answer_en": "Municipal transit reforms can substantially curb urban emissions."
                }
            """.trimIndent()
            val envelope = """
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          { "text": "${aiPayload.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")}" }
                        ]
                      }
                    }
                  ]
                }
            """.trimIndent()

            val aiOutcome = GeminiExamGraderService(
                json = json,
                httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, envelope) }
            ).evaluateProductiveSubmission(
                track = ExamTrack.IELTS,
                skill = ExamSkill.WRITING,
                promptSummary = "Discuss green cities",
                userResponse = "Urban transit helps reduce pollution.",
                targetMinWords = 150,
                apiKey = "test-key",
                model = "gemini-2.5-flash"
            )
            assertTrue(aiOutcome is ExamAiGradeOutcome.Success)
            val fb = (aiOutcome as ExamAiGradeOutcome.Success).feedback
            assertEquals(78, fb.scorePercent)
            assertEquals("Band 7.5", fb.bandLabel)
            assertEquals(1, fb.strengthsVi.size)
        }
    }

    @Test
    fun migration6To7_preservesDataAndStoresExamAttempts() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dbName = "test_migration_v6_to_v7.db"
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
                    "INSERT INTO achievements (achievement_id, unlocked_at, unlocked_date, seen_by_user) VALUES ('streak_3', 1000, '2026-12-01', 1)"
                )
                sqlite.version = 6
            }

            val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .addMigrations(
                    EnziiDatabaseMigrations.MIGRATION_6_7,
                    EnziiDatabaseMigrations.MIGRATION_7_8,
                    EnziiDatabaseMigrations.MIGRATION_8_9,
                    EnziiDatabaseMigrations.MIGRATION_9_10,
                    EnziiDatabaseMigrations.MIGRATION_10_11
                )
                .allowMainThreadQueries()
                .build()

            try {
                assertEquals(1, db.achievementDao().getAll().size)

                val key = ExamBankGenerator.buildExamKey(ExamTrack.IELTS, ExamSkill.READING, 1)
                db.examAttemptDao().insertAttempt(
                    ExamAttemptEntity(
                        examKey = key,
                        examType = ExamTrack.IELTS.code,
                        skill = ExamSkill.READING.code,
                        testNumber = 1,
                        title = "IELTS Reading • Test 01",
                        correctCount = 7,
                        totalQuestions = 8,
                        scorePercent = 88,
                        bandOrScoreLabel = "Band 8.5",
                        durationSpentSec = 540,
                        aiFeedbackSummary = "Tốt",
                        completedAt = 123456L
                    )
                )

                val latest = db.examAttemptDao().getLatestByKey(key)
                assertNotNull(latest)
                assertEquals("Band 8.5", latest!!.bandOrScoreLabel)
                val list = db.examAttemptDao().observeByTypeAndSkill(ExamTrack.IELTS.code, ExamSkill.READING.code).first()
                assertEquals(1, list.size)
            } finally {
                db.close()
                dbFile.delete()
            }
        }
    }
}
