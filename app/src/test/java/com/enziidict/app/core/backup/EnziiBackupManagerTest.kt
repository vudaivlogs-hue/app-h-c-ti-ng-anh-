package com.enziidict.app.core.backup

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.data.local.entity.DailyStudyLog
import com.enziidict.app.data.local.entity.DictionaryEntry
import com.enziidict.app.data.local.entity.MistakeItemEntity
import com.enziidict.app.data.local.entity.SavedWord
import com.enziidict.app.data.local.entity.UserStreakState
import com.enziidict.app.data.local.entity.WordFolder
import com.enziidict.app.data.local.entity.WritingSubmissionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class EnziiBackupManagerTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun exportAndRestore_roundTripsProgressAndNeverContainsApiKey() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val sourceDb = Room.inMemoryDatabaseBuilder(context, EnziiDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            val targetDb = Room.inMemoryDatabaseBuilder(context, EnziiDatabase::class.java)
                .allowMainThreadQueries()
                .build()

            try {
                val entryId = sourceDb.dictionaryDao().insertEntry(
                    DictionaryEntry(
                        word = "resilient",
                        wordNormalized = "resilient",
                        ipaUk = "/rɪˈzɪl.i.ənt/",
                        ipaUs = "/rɪˈzɪl.jənt/",
                        pos = "adj",
                        meaningVi = "kiên cường",
                        examplesJson = "[]",
                        synonymsJson = "[]",
                        collocationsJson = "[]",
                        cefrLevel = "C1",
                        frequencyRank = 1200
                    )
                )
                targetDb.dictionaryDao().insertEntry(
                    DictionaryEntry(
                        word = "resilient",
                        wordNormalized = "resilient",
                        ipaUk = "/rɪˈzɪl.i.ənt/",
                        ipaUs = "/rɪˈzɪl.jənt/",
                        pos = "adj",
                        meaningVi = "kiên cường",
                        examplesJson = "[]",
                        synonymsJson = "[]",
                        collocationsJson = "[]",
                        cefrLevel = "C1",
                        frequencyRank = 1200
                    )
                )

                val folderId = sourceDb.wordFolderDao().insertFolder(
                    WordFolder(
                        name = "IELTS Core",
                        iconName = "star",
                        colorHex = "#0B7A75",
                        createdAt = 100L,
                        isBuiltIn = false,
                        cefrLevel = "IELTS",
                        topicKey = null
                    )
                )
                sourceDb.savedWordDao().insertSavedWord(
                    SavedWord(
                        entryId = entryId,
                        folderId = folderId,
                        folderName = "IELTS Core",
                        easeFactor = 2.6,
                        intervalDays = 6,
                        repetitions = 2,
                        lapses = 0,
                        state = "REVIEW",
                        nextReviewAt = 999999L,
                        lastReviewedAt = 50000L,
                        createdAt = 1000L
                    )
                )
                sourceDb.studyProgressDao().upsertStreakState(
                    UserStreakState(id = 1, currentStreak = 9, longestStreak = 12, freezeCount = 2, lastActiveDate = "2026-12-25", dailyXpGoal = 50)
                )
                sourceDb.studyProgressDao().upsertLog(
                    DailyStudyLog(dateYyyyMmDd = "2026-12-25", wordsReviewed = 10, wordsLearned = 4, speakingMinutes = 5, shadowingCount = 2, xpEarned = 65, goalCompleted = true)
                )
                sourceDb.writingDao().insertSubmission(
                    WritingSubmissionEntity(
                        promptId = "write_a1_introduce_self",
                        levelCode = "A1",
                        promptTitleVi = "Giới thiệu bản thân",
                        userText = "Hello! I am Minh.",
                        wordCount = 4,
                        scorePercent = 80,
                        bandLabel = "B1",
                        aiFeedbackJson = null,
                        updatedAt = 2000L
                    )
                )
                sourceDb.mistakeDao().upsert(
                    MistakeItemEntity(
                        mistakeKey = "GRAMMAR:test_1",
                        sourceSkill = "GRAMMAR",
                        promptText = "She ___ home.",
                        expectedAnswer = "goes",
                        userAnswer = "go",
                        explanationVi = "Số ít thêm -es",
                        wrongCount = 2,
                        consecutiveCorrect = 0,
                        isResolved = false,
                        updatedAt = 3000L
                    )
                )

                val exported = EnziiBackupManager(sourceDb, json).exportToJson()
                assertFalse(exported.contains("AIza"))
                assertFalse(exported.contains("apiKey", ignoreCase = true))

                val restoreResult = EnziiBackupManager(targetDb, json).restoreFromJson(exported)
                assertTrue(restoreResult.isSuccess)
                val summary = restoreResult.getOrThrow()
                assertEquals(1, summary.foldersRestored)
                assertEquals(1, summary.savedWordsRestored)
                assertEquals(1, summary.studyLogsRestored)
                assertEquals(1, summary.writingRestored)
                assertEquals(1, summary.mistakesRestored)

                assertEquals(9, targetDb.studyProgressDao().getStreakState()?.currentStreak)
                assertEquals(1, targetDb.writingDao().getAllSubmissions().size)
                assertEquals(1, targetDb.mistakeDao().observeActiveCount().first())
            } finally {
                sourceDb.close()
                targetDb.close()
            }
        }
    }
}
