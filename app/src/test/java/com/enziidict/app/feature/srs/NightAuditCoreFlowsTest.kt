package com.enziidict.app.feature.srs

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.core.database.MistakeRepository
import com.enziidict.app.core.database.MistakeSourceSkill
import com.enziidict.app.core.model.ExamTrack
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.feature.audio.HandsFreePlaybackController
import com.enziidict.app.feature.audio.HandsFreeQueueItem
import com.enziidict.app.feature.listening.ListeningTranscriptHelper
import com.enziidict.app.feature.writing.WritingPrompt
import com.enziidict.app.feature.writing.WritingTextHelper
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NightAuditCoreFlowsTest {

    @Test
    fun flashcardOptionalRecall_blankInputDoesNotLogMistakeWhileWrongInputDoes() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = Room.inMemoryDatabaseBuilder(context, EnziiDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            try {
                val mistakeRepo = MistakeRepository(db.mistakeDao())

                // Simulate optional flip with blank input -> no mistake logged
                val blankInput = "   "
                if (blankInput.trim().isNotEmpty()) {
                    mistakeRepo.recordMistake(
                        sourceSkill = MistakeSourceSkill.FLASHCARD,
                        promptText = "kiên cường",
                        expectedAnswer = "resilient",
                        userAnswer = blankInput
                    )
                }
                assertEquals(0, mistakeRepo.observeActiveCount().first())

                // Simulate matched input -> no mistake logged
                val correctEval = FlashcardRecallValidator.evaluate(
                    mode = FlashcardRecallMode.TYPE_ENGLISH,
                    userInput = "Resilient",
                    targetWordEn = "resilient",
                    targetMeaningVi = "kiên cường"
                )
                assertTrue(correctEval.isMatch)
                assertEquals(0, mistakeRepo.observeActiveCount().first())

                // Simulate wrong input -> still flips, and logs 1 mistake
                val wrongEval = FlashcardRecallValidator.evaluate(
                    mode = FlashcardRecallMode.TYPE_ENGLISH,
                    userInput = "resilience",
                    targetWordEn = "resilient",
                    targetMeaningVi = "kiên cường"
                )
                assertFalse(wrongEval.isMatch)
                mistakeRepo.recordMistake(
                    sourceSkill = MistakeSourceSkill.FLASHCARD,
                    promptText = "[Gõ tiếng Anh] kiên cường",
                    expectedAnswer = "resilient",
                    userAnswer = "resilience"
                )
                assertEquals(1, mistakeRepo.observeActiveCount().first())
            } finally {
                db.close()
            }
        }
    }

    @Test
    fun handsFreePlaybackController_managesQueueBoundsAndSleepTimer() {
        val controller = HandsFreePlaybackController()

        controller.setQueue(emptyList())
        assertTrue(controller.state.value.queue.isEmpty())
        assertNotNull(controller.state.value.statusNote)

        val items = listOf(
            HandsFreeQueueItem(id = "1", titleEn = "resilient", meaningVi = "kiên cường"),
            HandsFreeQueueItem(id = "2", titleEn = "adaptable", meaningVi = "dễ thích nghi")
        )
        controller.setQueue(items, resetIndex = true)
        assertNull(controller.state.value.statusNote)
        assertEquals("resilient", controller.state.value.currentItem?.titleEn)

        controller.updateConfig { it.copy(sleepTimerMinutes = 20, speechRate = 0.75f, speakExample = false) }
        assertEquals(20, controller.state.value.config.sleepTimerMinutes)
        assertEquals(0.75f, controller.state.value.config.speechRate, 0.001f)
        assertFalse(controller.state.value.config.speakExample)

        controller.updateConfig { it.copy(sleepTimerMinutes = 0) }
        assertEquals(0L, controller.state.value.sleepEndsAtMillis)
    }

    @Test
    fun listeningTranscriptHelper_splitsTokensAndStripsSmartPunctuation() {
        val tokens = ListeningTranscriptHelper.splitTokens("  “Don’t,”   he  said!  ")
        assertEquals(3, tokens.size)
        assertEquals("don’t", ListeningTranscriptHelper.extractLookupWord("“Don’t,”"))
        assertEquals("coffee", ListeningTranscriptHelper.extractLookupWord("(Coffee!)"))
        assertEquals("", ListeningTranscriptHelper.extractLookupWord("..."))
    }

    @Test
    fun writingModels_mapsAllEightLevelsToExamTracksAndHandlesWordCounting() {
        val expectedTracks = mapOf(
            "A1" to ExamTrack.A1_B1,
            "A2" to ExamTrack.A1_B1,
            "B1" to ExamTrack.A1_B1,
            "B2" to ExamTrack.B2_C2,
            "C1" to ExamTrack.B2_C2,
            "C2" to ExamTrack.B2_C2,
            "IELTS" to ExamTrack.IELTS,
            "TOEIC" to ExamTrack.TOEIC
        )
        VocabPackLevel.entries.forEach { level ->
            val prompt = WritingPrompt(
                id = "p_${level.code}",
                levelCode = level.code,
                taskType = "Essay",
                titleVi = "Tiêu đề",
                promptEn = "Prompt",
                promptVi = "Đề",
                minWords = 50
            )
            assertEquals(level, prompt.resolvedLevel)
            assertEquals(expectedTracks[level.code], prompt.toExamTrack())
        }

        assertEquals(0, WritingTextHelper.countWords(" \n\t "))
        assertEquals(4, WritingTextHelper.countWords("One  two\nthree\tfour."))
        assertEquals("First, in my view", WritingTextHelper.appendPhrase("First,", "in my view"))
    }
}
