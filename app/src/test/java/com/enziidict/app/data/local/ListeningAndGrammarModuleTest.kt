package com.enziidict.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.network.GeminiGrammarTutorService
import com.enziidict.app.core.network.GeminiHttpExecutor
import com.enziidict.app.core.network.GrammarAiExplainOutcome
import com.enziidict.app.core.network.GrammarAiGenerateOutcome
import com.enziidict.app.core.network.HttpPostResponse
import com.enziidict.app.data.local.entity.GrammarProgressEntity
import com.enziidict.app.data.local.entity.ListeningProgressEntity
import com.enziidict.app.feature.grammar.GrammarCategory
import com.enziidict.app.feature.grammar.GrammarExerciseType
import com.enziidict.app.feature.grammar.GrammarRepository
import com.enziidict.app.feature.listening.ListeningLevelGroup
import com.enziidict.app.feature.listening.ListeningRepository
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
class ListeningAndGrammarModuleTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun listeningLessonsAsset_parsesAllFourLevelsWithLinesAndQuestions() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val lessons = ListeningRepository(context, json).getLessons()
            assertTrue("Expected >= 12 lessons, found ${lessons.size}", lessons.size >= 12)

            val levelCodes = lessons.map { it.levelGroup }.toSet()
            assertTrue(levelCodes.contains(ListeningLevelGroup.A1_A2.code))
            assertTrue(levelCodes.contains(ListeningLevelGroup.B1_B2.code))
            assertTrue(levelCodes.contains(ListeningLevelGroup.C1_C2.code))
            assertTrue(levelCodes.contains(ListeningLevelGroup.IELTS_TOEIC.code))

            lessons.forEach { lesson ->
                assertTrue("Lesson ${lesson.id} should have >= 4 lines", lesson.lines.size >= 4)
                assertTrue("Lesson ${lesson.id} should have >= 3 MCQs", lesson.questions.size >= 3)
                lesson.questions.forEach { q ->
                    assertTrue(
                        "Invalid correctIndex=${q.correctIndex} for ${lesson.id}/${q.id}",
                        q.correctIndex in q.options.indices
                    )
                }
            }
        }
    }

    @Test
    fun grammarTopicsAsset_parsesAllSevenCategoriesAndAllThreeExerciseTypes() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val topics = GrammarRepository(context, json).getTopics()
            assertTrue("Expected >= 14 grammar topics, found ${topics.size}", topics.size >= 14)

            val expectedCategories = GrammarCategory.entries
                .filter { it != GrammarCategory.ALL }
                .map { it.code }
                .toSet()
            val actualCategories = topics.map { it.category }.toSet()
            assertTrue(
                "Missing grammar categories: ${expectedCategories - actualCategories}",
                actualCategories.containsAll(expectedCategories)
            )

            val seenTypes = mutableSetOf<GrammarExerciseType>()
            topics.forEach { topic ->
                assertTrue(topic.formulas.isNotEmpty())
                assertTrue(topic.commonMistakes.isNotEmpty())
                assertTrue(topic.exercises.size >= 3)
                topic.exercises.forEach { ex ->
                    seenTypes.add(ex.exerciseType)
                    when (ex.exerciseType) {
                        GrammarExerciseType.MCQ -> assertTrue(ex.correctIndex in ex.options.indices)
                        GrammarExerciseType.FILL_BLANK -> assertTrue(ex.acceptedAnswers.isNotEmpty())
                        GrammarExerciseType.WORD_ORDER -> {
                            assertTrue(ex.scrambledWords.isNotEmpty())
                            assertTrue(ex.correctSentence.isNotBlank())
                        }
                    }
                }
            }
            assertEquals(GrammarExerciseType.entries.toSet(), seenTypes)
        }
    }

    @Test
    fun migration7To8_preservesExamAttemptsAndPersistsSkillProgress() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val dbName = "test_migration_v7_to_v8.db"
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
                    INSERT INTO exam_attempts (
                        exam_key, exam_type, skill, test_number, title,
                        correct_count, total_questions, score_percent, band_or_score_label,
                        duration_spent_sec, ai_feedback_summary, completed_at
                    ) VALUES ('IELTS_READING_1', 'IELTS', 'READING', 1, 'Test 01', 10, 12, 83, 'Band 7.5', 420, NULL, 123456)
                    """.trimIndent()
                )
                sqlite.version = 7
            }

            val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .addMigrations(
                    EnziiDatabaseMigrations.MIGRATION_7_8,
                    EnziiDatabaseMigrations.MIGRATION_8_9,
                    EnziiDatabaseMigrations.MIGRATION_9_10,
                    EnziiDatabaseMigrations.MIGRATION_10_11
                )
                .allowMainThreadQueries()
                .build()

            try {
                val attempts = db.examAttemptDao().observeAllAttempts().first()
                assertEquals(1, attempts.size)
                assertEquals("IELTS_READING_1", attempts.first().examKey)

                val dao = db.skillProgressDao()
                dao.upsertListeningProgress(
                    ListeningProgressEntity(
                        lessonId = "list_a1_coffee",
                        comprehensionBestScore = 100,
                        dictationBestScore = 88,
                        completedComprehension = true,
                        completedDictation = true,
                        updatedAt = 999L
                    )
                )
                val savedListening = dao.getListeningProgress("list_a1_coffee")
                assertNotNull(savedListening)
                assertEquals(100, savedListening!!.comprehensionBestScore)
                assertTrue(savedListening.completedDictation)

                dao.upsertGrammarProgress(
                    GrammarProgressEntity(
                        topicId = "gram_tenses_present",
                        correctCount = 4,
                        totalExercises = 4,
                        bestScorePercent = 100,
                        isCompleted = true,
                        updatedAt = 999L
                    )
                )
                val savedGrammar = dao.getGrammarProgress("gram_tenses_present")
                assertNotNull(savedGrammar)
                assertEquals(4, savedGrammar!!.correctCount)
                assertTrue(savedGrammar.isCompleted)
            } finally {
                db.close()
                dbFile.delete()
            }
        }
    }

    @Test
    fun geminiGrammarTutorService_parsesExplanationAndExtraExercisesAndHandlesBlankKey() {
        runBlocking {
            val noKeyExplain = GeminiGrammarTutorService(
                json = json,
                httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(500, "") }
            ).explainAnswerWithAi(
                topicTitle = "Hiện tại đơn",
                questionPrompt = "Water _____ at 100°C.",
                userAnswer = "boil",
                correctAnswer = "boils",
                baseExplanationVi = "Chủ ngữ không đếm được đi với V-s.",
                apiKey = "",
                model = "gemini-2.5-flash"
            )
            assertTrue(noKeyExplain is GrammarAiExplainOutcome.Unavailable)

            val explainJson = """
                {
                  "explanation_vi": "Danh từ không đếm được 'Water' luôn chia động từ ngôi 3 số ít thêm -s.",
                  "memory_tip_vi": "Chất lỏng/khái niệm không đếm được = ngôi It → thêm -s."
                }
            """.trimIndent()
            val explainEnvelope = wrapGeminiEnvelope(explainJson)
            val explainOk = GeminiGrammarTutorService(
                json = json,
                httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, explainEnvelope) }
            ).explainAnswerWithAi(
                topicTitle = "Hiện tại đơn",
                questionPrompt = "Water _____ at 100°C.",
                userAnswer = "boil",
                correctAnswer = "boils",
                baseExplanationVi = "",
                apiKey = "fake-key",
                model = "gemini-2.5-flash"
            )
            assertTrue(explainOk is GrammarAiExplainOutcome.Success)
            val expSuccess = explainOk as GrammarAiExplainOutcome.Success
            assertTrue(expSuccess.explanationVi.contains("Water"))
            assertTrue(expSuccess.memoryTipVi.isNotBlank())

            val genJson = """
                {
                  "exercises": [
                    {
                      "id": "ai_1",
                      "type": "MCQ",
                      "prompt": "She _____ to yoga class every Tuesday.",
                      "options": ["go", "goes", "going", "is go"],
                      "correct_index": 1,
                      "explanation_vi": "Thói quen lặp lại với chủ ngữ She → goes."
                    },
                    {
                      "id": "ai_2",
                      "type": "FILL_BLANK",
                      "prompt": "The museum _____ (open) at 9:00 AM daily.",
                      "accepted_answers": ["opens"],
                      "hint_vi": "Lịch trình cố định số ít.",
                      "explanation_vi": "Lịch mở cửa dùng Hiện tại đơn: opens."
                    }
                  ]
                }
            """.trimIndent()
            val genEnvelope = wrapGeminiEnvelope(genJson)
            val genOk = GeminiGrammarTutorService(
                json = json,
                httpExecutor = GeminiHttpExecutor { _, _ -> HttpPostResponse(200, genEnvelope) }
            ).generateExtraExercisesWithAi(
                topicTitle = "Hiện tại đơn",
                formulasSummary = "S + V(s/es)",
                levelBadge = "A1–A2",
                apiKey = "fake-key",
                model = "gemini-2.5-flash"
            )
            assertTrue(genOk is GrammarAiGenerateOutcome.Success)
            val generated = (genOk as GrammarAiGenerateOutcome.Success).exercises
            assertEquals(2, generated.size)
            assertTrue(generated.all { it.isAiGenerated })
            assertEquals(GrammarExerciseType.MCQ, generated[0].exerciseType)
            assertEquals(GrammarExerciseType.FILL_BLANK, generated[1].exerciseType)
        }
    }

    private fun wrapGeminiEnvelope(innerJson: String): String {
        val escaped = innerJson
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
        return """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "$escaped" }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
    }
}
