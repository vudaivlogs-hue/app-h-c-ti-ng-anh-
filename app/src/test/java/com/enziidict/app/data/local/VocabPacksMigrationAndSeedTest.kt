package com.enziidict.app.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.database.DictionaryRepository
import com.enziidict.app.core.database.VocabPackAsset
import com.enziidict.app.core.database.VocabPackSeeder
import com.enziidict.app.core.database.VocabPacksRootDto
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.entity.DictionaryEntry
import com.enziidict.app.data.local.entity.SavedWord
import com.enziidict.app.data.local.entity.WordFolder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VocabPacksMigrationAndSeedTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `all 8 per-level vocab JSON assets cover A1-C2, IELTS, TOEIC with 62 unique topics and 1240 words`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val seenTopicIds = mutableSetOf<String>()
        val seenTitlesLower = mutableSetOf<String>()
        val seenLevels = mutableSetOf<String>()
        var totalWords = 0

        VocabPackAsset.entries.forEach { asset ->
            val raw = context.assets.open(asset.fileName)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = json.decodeFromString<VocabPacksRootDto>(raw)
            root.packs.forEach { pack ->
                seenLevels.add(pack.level)
                assertEquals(asset.levelCode, pack.level)
                pack.topics.forEach { topic ->
                    assertTrue("Duplicate topicId ${topic.topicId}", seenTopicIds.add(topic.topicId))
                    assertTrue(
                        "Duplicate titleVi ${topic.titleVi}",
                        seenTitlesLower.add(topic.titleVi.trim().lowercase())
                    )
                    assertEquals("Topic ${topic.topicId} should have 20 words", 20, topic.words.size)
                    val seenInTopic = mutableSetOf<String>()
                    topic.words.forEach { word ->
                        val norm = word.word.trim().lowercase()
                        assertTrue("Duplicate word '$norm' in ${topic.topicId}", seenInTopic.add(norm))
                        assertTrue(word.phonetic.isNotBlank())
                        assertTrue(word.partOfSpeech.isNotBlank())
                        assertTrue(word.meaningVi.isNotBlank())
                        assertTrue(word.exampleEn.isNotBlank())
                        assertTrue(word.exampleVi.isNotBlank())
                        assertEquals(topic.topicId, word.topicId)
                        assertTrue(word.imageQuery.isNotBlank())
                        if (pack.level in setOf("B2", "C1", "C2", "IELTS", "TOEIC")) {
                            assertTrue(
                                "Missing collocation for ${word.word} (${pack.level})",
                                word.collocation.isNotBlank()
                            )
                        }
                        totalWords += 1
                    }
                }
            }
        }

        assertEquals(
            setOf("A1", "A2", "B1", "B2", "C1", "C2", "IELTS", "TOEIC"),
            seenLevels
        )
        assertEquals(62, seenTopicIds.size)
        assertEquals(62, seenTitlesLower.size)
        assertEquals(1_240, totalWords)
    }

    @Test
    fun `VocabPackLevel isHighLevelCode identifies B2-C2, IELTS and TOEIC accurately`() {
        listOf("B2", "C1", "C2", "IELTS", "TOEIC", "ielts", " b2 ").forEach { code ->
            assertTrue("Expected high level for '$code'", VocabPackLevel.isHighLevelCode(code))
        }
        listOf("A1", "A2", "B1", "", null, "ALL").forEach { code ->
            assertFalse("Expected non-high level for '$code'", VocabPackLevel.isHighLevelCode(code))
        }
    }

    @Test
    fun `lazy batch seeding expands existing topics and preserves user SRS progress without duplicates`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_vocab_packs_lazy_batch.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .allowMainThreadQueries()
            .build()

        try {
            // Pre-existing personal folder + reviewed personal word
            val personalId = db.wordFolderDao().insertFolder(
                WordFolder(
                    name = "Từ cá nhân",
                    iconName = "folder",
                    colorHex = "#0D9488",
                    createdAt = 1_000L
                )
            )
            val personalEntryId = db.dictionaryDao().insertEntry(
                DictionaryEntry(
                    word = "customword",
                    wordNormalized = "customword",
                    ipaUk = "/ˈkʌstəm/",
                    ipaUs = "/ˈkʌstəm/",
                    pos = "noun",
                    meaningVi = "từ cá nhân",
                    examplesJson = "[]",
                    synonymsJson = "[]",
                    collocationsJson = "[]",
                    cefrLevel = "B1",
                    frequencyRank = 500
                )
            )
            db.savedWordDao().insertSavedWord(
                SavedWord(
                    entryId = personalEntryId,
                    folderId = personalId,
                    folderName = "Từ cá nhân",
                    easeFactor = 2.7,
                    intervalDays = 12,
                    repetitions = 5,
                    lapses = 0,
                    state = "REVIEW",
                    nextReviewAt = 9_999_999_999_999L,
                    lastReviewedAt = 2_000L,
                    createdAt = 1_000L
                )
            )

            // Simulate an older version that already had 1 reviewed word in `a1_food_drinks`
            val oldFoodFolderId = db.wordFolderDao().insertFolder(
                WordFolder(
                    name = "Thức ăn & Đồ uống",
                    iconName = "restaurant",
                    colorHex = "#EA580C",
                    createdAt = 1_500L,
                    isBuiltIn = true,
                    cefrLevel = "A1",
                    topicKey = "a1_food_drinks"
                )
            )
            val waterEntryId = db.dictionaryDao().insertEntry(
                DictionaryEntry(
                    word = "water",
                    wordNormalized = "water",
                    ipaUk = "/ˈwɔːtər/",
                    ipaUs = "/ˈwɔːtər/",
                    pos = "noun",
                    meaningVi = "nước uống",
                    examplesJson = "[]",
                    synonymsJson = "[]",
                    collocationsJson = "[]",
                    cefrLevel = "A1",
                    frequencyRank = 50
                )
            )
            db.savedWordDao().insertSavedWord(
                SavedWord(
                    entryId = waterEntryId,
                    folderId = oldFoodFolderId,
                    folderName = "Thức ăn & Đồ uống",
                    easeFactor = 2.65,
                    intervalDays = 10,
                    repetitions = 4,
                    lapses = 0,
                    state = "REVIEW",
                    nextReviewAt = 8_888_888_888_888L,
                    lastReviewedAt = 2_500L,
                    createdAt = 1_500L
                )
            )

            val seeder = VocabPackSeeder(
                context = context,
                database = db,
                dictionaryDao = db.dictionaryDao(),
                wordFolderDao = db.wordFolderDao(),
                savedWordDao = db.savedWordDao(),
                json = json
            )

            // 1. Fast core A1 lazy seed: upgrades `a1_food_drinks` (+19 new words) + adds 7 other A1 topics (+140 words)
            val coreRun = seeder.seedCoreIfNeeded()
            assertFalse(coreRun.skippedAlreadySeeded)
            assertEquals(8, coreRun.topicsEnsured)
            assertEquals(159, coreRun.wordsLinked)

            // Previously reviewed built-in word keeps its exact SRS progress
            val preservedWater = db.savedWordDao().findSavedWordByFolderId(oldFoodFolderId, waterEntryId)!!
            assertEquals(4, preservedWater.repetitions)
            assertEquals(10, preservedWater.intervalDays)
            assertEquals(2.65, preservedWater.easeFactor, 0.001)

            // 2. User expands IELTS -> lazy batch seed 8 IELTS topics (160 words)
            val ieltsRun = seeder.seedForLevelIfNeeded("IELTS")
            assertFalse(ieltsRun.skippedAlreadySeeded)
            assertEquals(8, ieltsRun.topicsEnsured)
            assertEquals(160, ieltsRun.wordsLinked)

            val bioEntry = db.dictionaryDao().findExact("biodiversity").firstOrNull()
            assertNotNull(bioEntry)
            assertTrue(bioEntry!!.collocationsJson.contains("protect biodiversity"))

            // 3. Seed remaining 6 levels (46 topics, 920 words)
            val restRun = seeder.seedAllIfNeeded()
            assertFalse(restRun.skippedAlreadySeeded)
            assertEquals(46, restRun.topicsEnsured)
            assertEquals(920, restRun.wordsLinked)

            // 4. Subsequent runs are 100% idempotent
            val repeatRun = seeder.seedAllIfNeeded()
            assertTrue(repeatRun.skippedAlreadySeeded)
            assertEquals(0, repeatRun.wordsLinked)

            assertEquals(62, db.wordFolderDao().countBuiltInFolders())
            assertEquals(1_241, db.savedWordDao().observeTotalCount().first())

            val preservedPersonal = db.savedWordDao().findSavedWordByFolderId(personalId, personalEntryId)!!
            assertEquals(5, preservedPersonal.repetitions)
            assertEquals(12, preservedPersonal.intervalDays)

            // 5. Level-wide queries ("Học cả nhóm") return exact built-in counts and exclude personal folders
            val now = System.currentTimeMillis() + 60_000L
            assertEquals(0, db.savedWordDao().getDueWordsByCefrLevel("A1", now, limit = 200).size) // unstudied words are not due
            assertEquals(160, db.savedWordDao().getAllWordsByCefrLevel("A1", limit = 200).size)
            assertEquals(180, db.savedWordDao().getAllWordsByCefrLevel("B1", limit = 200).size)
            assertEquals(0, db.savedWordDao().getDueWordsByCefrLevel("IELTS", now, limit = 200).size)
            assertEquals(160, db.savedWordDao().getAllWordsByCefrLevel("IELTS", limit = 200).size)
            assertEquals(160, db.savedWordDao().getAllWordsByCefrLevel("TOEIC", limit = 200).size)
            val b1Words = db.savedWordDao().getAllWordsByCefrLevel("B1", limit = 200)
            assertTrue(b1Words.none { it.entry.word == "customword" })
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `pre-seeded 1240 built-in words report zero dueCount and zero learnedCount until actually studied`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_srs_due_zero_on_preseed.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .allowMainThreadQueries()
            .build()

        try {
            val seeder = VocabPackSeeder(
                context = context,
                database = db,
                dictionaryDao = db.dictionaryDao(),
                wordFolderDao = db.wordFolderDao(),
                savedWordDao = db.savedWordDao(),
                json = json
            )

            val seeded = seeder.seedAllIfNeeded()
            assertEquals(62, seeded.topicsEnsured)
            assertEquals(1_240, seeded.wordsLinked)

            val now = System.currentTimeMillis() + 60_000L
            assertEquals(1_240, db.savedWordDao().observeTotalCount().first())
            assertEquals(0, db.savedWordDao().observeDueCount(now).first())
            assertEquals(0, db.savedWordDao().observeLearnedCount().first())
            assertTrue(db.savedWordDao().getDueWords(now, limit = 50).isEmpty())

            // Simulate user studying 1 card and it becoming due for review
            val foodFolder = db.wordFolderDao().findByTopicKey("a1_food_drinks")!!
            val firstCard = db.savedWordDao().getAllWordsByFolderId(foodFolder.id, limit = 1).first()
            assertEquals(0L, firstCard.savedWord.nextReviewAt)
            assertEquals(0L, firstCard.savedWord.lastReviewedAt)

            db.savedWordDao().updateSavedWord(
                firstCard.savedWord.copy(
                    repetitions = 1,
                    intervalDays = 1,
                    state = "REVIEW",
                    lastReviewedAt = now - 10_000L,
                    nextReviewAt = now - 1_000L
                )
            )

            assertEquals(1, db.savedWordDao().observeLearnedCount().first())
            assertEquals(1, db.savedWordDao().observeDueCount(now).first())
            assertEquals(1, db.savedWordDao().getDueWords(now, limit = 50).size)
            assertEquals(1, db.savedWordDao().getDueWordsByCefrLevel("A1", now, limit = 200).size)
        } finally {
            db.close()
            dbFile.delete()
        }
    }

    @Test
    fun `migration v4 to v5 and VocabPackSeeder preserve personal folders and seed idempotently`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_vocab_packs_v4_to_v5.db"
        val dbFile = context.getDatabasePath(dbName)
        dbFile.parentFile?.mkdirs()
        if (dbFile.exists()) dbFile.delete()

        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        sqlite.use { rawDb ->
            rawDb.execSQL(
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
            rawDb.execSQL("CREATE INDEX idx_dict_word_prefix ON dictionary_entries (word_normalized, frequency_rank)")
            rawDb.execSQL("CREATE INDEX idx_dict_exact_word_pos ON dictionary_entries (word_normalized, pos)")
            rawDb.execSQL("CREATE INDEX idx_dict_cefr_pos ON dictionary_entries (cefr_level, pos, frequency_rank)")
            rawDb.execSQL(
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
            rawDb.execSQL(
                """
                CREATE TABLE word_folders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    name TEXT NOT NULL,
                    icon_name TEXT NOT NULL,
                    color_hex TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            rawDb.execSQL("CREATE UNIQUE INDEX idx_word_folders_name_unique ON word_folders (name)")
            rawDb.execSQL(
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
            rawDb.execSQL("CREATE UNIQUE INDEX idx_saved_words_unique_entry_folder_id ON saved_words (folder_id, entry_id)")
            rawDb.execSQL("CREATE INDEX idx_saved_words_due_queue ON saved_words (folder_id, next_review_at)")
            rawDb.execSQL("CREATE INDEX idx_saved_words_entry_id ON saved_words (entry_id)")
            rawDb.execSQL(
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
            rawDb.execSQL("CREATE INDEX idx_speaking_sessions_time ON speaking_sessions (started_at)")
            rawDb.execSQL(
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
            rawDb.execSQL("CREATE INDEX idx_speaking_messages_session ON speaking_messages (session_id, created_at)")
            rawDb.execSQL(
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
            rawDb.execSQL("CREATE INDEX idx_articles_level ON bilingual_articles (cefr_level, updated_at)")
            rawDb.execSQL(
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
            rawDb.execSQL(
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
            rawDb.execSQL(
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
            rawDb.execSQL(
                """
                CREATE TABLE locked_apps (
                    package_name TEXT NOT NULL,
                    app_label TEXT NOT NULL,
                    added_at INTEGER NOT NULL,
                    PRIMARY KEY(package_name)
                )
                """.trimIndent()
            )

            // Pre-existing personal folder and saved word in v4
            rawDb.execSQL(
                """
                INSERT INTO dictionary_entries (
                    id, word, word_normalized, ipa_uk, ipa_us, pos, meaning_vi,
                    examples_json, synonyms_json, collocations_json, cefr_level, frequency_rank
                ) VALUES (1, 'resilient', 'resilient', '/rɪˈzɪliənt/', '/rɪˈzɪljənt/', 'adjective', 'kiên cường', '[]', '[]', '[]', 'B2', 120)
                """.trimIndent()
            )
            rawDb.execSQL(
                "INSERT INTO word_folders (id, name, icon_name, color_hex, created_at) VALUES (1, 'Từ của tôi', 'folder', '#1D4ED8', 1000)"
            )
            rawDb.execSQL(
                """
                INSERT INTO saved_words (
                    id, entry_id, folder_id, folder_name, ease_factor, interval_days,
                    repetitions, lapses, state, next_review_at, last_reviewed_at, created_at
                ) VALUES (10, 1, 1, 'Từ của tôi', 2.7, 12, 5, 0, 'REVIEW', 9999999999999, 2000, 1000)
                """.trimIndent()
            )
            rawDb.version = 4
        }

        val db = Room.databaseBuilder(context, EnziiDatabase::class.java, dbName)
            .addMigrations(
                EnziiDatabaseMigrations.MIGRATION_4_5,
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
            val personal = db.wordFolderDao().findByName("Từ của tôi")
            assertNotNull(personal)
            assertFalse(personal!!.isBuiltIn)

            val seeder = VocabPackSeeder(
                context = context,
                database = db,
                dictionaryDao = db.dictionaryDao(),
                wordFolderDao = db.wordFolderDao(),
                savedWordDao = db.savedWordDao(),
                json = json
            )

            val firstRun = seeder.seedIfNeeded()
            assertFalse(firstRun.skippedAlreadySeeded)
            assertEquals(62, firstRun.topicsEnsured)
            assertEquals(1_240, firstRun.wordsLinked)

            // Idempotent second run inserts zero duplicates
            val secondRun = seeder.seedIfNeeded()
            assertTrue(secondRun.skippedAlreadySeeded)
            assertEquals(0, secondRun.wordsLinked)

            // Pre-existing personal word SM-2 state must be preserved intact
            val preservedPersonalWord = db.savedWordDao().findSavedWordByFolderId(personal.id, 1L)!!
            assertEquals(5, preservedPersonalWord.repetitions)
            assertEquals(12, preservedPersonalWord.intervalDays)

            // Built-in folders cannot be renamed or deleted
            val builtIn = db.wordFolderDao().findByTopicKey("a1_food_drinks")!!
            assertTrue(builtIn.isBuiltIn)
            assertEquals("A1", builtIn.cefrLevel)
            val repo = DictionaryRepository(
                dictionaryDao = db.dictionaryDao(),
                wordFolderDao = db.wordFolderDao(),
                savedWordDao = db.savedWordDao(),
                json = json
            )
            assertFalse(repo.renameFolder(builtIn.id, "Đổi tên"))
            assertFalse(repo.deleteFolder(builtIn.id))

            val topicCards = db.savedWordDao().getAllWordsByFolderId(builtIn.id, limit = 30)
            assertEquals(20, topicCards.size)
            assertEquals(1_241, db.savedWordDao().observeTotalCount().first())
        } finally {
            db.close()
            dbFile.delete()
        }
    }
}
