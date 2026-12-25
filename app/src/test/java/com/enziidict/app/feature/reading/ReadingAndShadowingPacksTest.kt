package com.enziidict.app.feature.reading

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.enziidict.app.R
import com.enziidict.app.core.audio.DetailedPronunciationResult
import com.enziidict.app.core.audio.DetailedWordMatch
import com.enziidict.app.core.audio.PronunciationScorer
import com.enziidict.app.core.audio.WordMatchStatus
import com.enziidict.app.core.model.VocabPackLevel
import com.enziidict.app.data.local.EnziiDatabase
import com.enziidict.app.feature.shadowing.ShadowingRepository
import com.enziidict.app.widget.EnziiWidgetDataHelper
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
class ReadingAndShadowingPacksTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun readingArticlesAsset_hasTwoArticlesForEachOfEightLevels() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val db = Room.inMemoryDatabaseBuilder(context, EnziiDatabase::class.java)
                .allowMainThreadQueries()
                .build()
            try {
                val repo = ReadingRepository(context, db.readingDao(), json)
                val articles = repo.loadSeedArticlesFromAssets()
                assertEquals(16, articles.size)
                VocabPackLevel.entries.forEach { lvl ->
                    val count = articles.count { it.cefrLevel.equals(lvl.code, ignoreCase = true) }
                    assertEquals("Expected 2 reading articles for ${lvl.code}", 2, count)
                }
                repo.ensureSeeded()
                repo.ensureSeeded()
                assertEquals(16, db.readingDao().getAllArticles().size)
            } finally {
                db.close()
            }
        }
    }

    @Test
    fun shadowingPacksAsset_hasThreeItemsForEachOfEightLevels() {
        runBlocking {
            val context = ApplicationProvider.getApplicationContext<Context>()
            val items = ShadowingRepository(context, json).getPackItems()
            assertEquals(24, items.size)
            VocabPackLevel.entries.forEach { lvl ->
                val count = items.count { it.levelCode.equals(lvl.code, ignoreCase = true) }
                assertEquals("Expected 3 shadowing items for ${lvl.code}", 3, count)
            }
        }
    }

    @Test
    fun pronunciationScorer_detectsDroppedEndingSounds() {
        val sample = DetailedPronunciationResult(
            scorePercent = 60,
            wordMatches = listOf(
                DetailedWordMatch("She", "she", WordMatchStatus.CORRECT, "she"),
                DetailedWordMatch("finished", "finished", WordMatchStatus.MISPRONOUNCED, "finish"),
                DetailedWordMatch("tickets", "tickets", WordMatchStatus.MISPRONOUNCED, "ticket"),
                DetailedWordMatch("fast", "fast", WordMatchStatus.MISSED, null)
            ),
            trickyWords = listOf("finished", "tickets", "fast")
        )
        val issues = PronunciationScorer.detectEndingSoundIssues(sample)
        assertEquals(3, issues.size)
        assertTrue(issues.any { it.expectedWord == "finished" && it.targetEnding == "-ed" })
        assertTrue(issues.any { it.expectedWord == "tickets" && it.targetEnding == "-s" })
        assertTrue(issues.any { it.expectedWord == "fast" && it.targetEnding == "-t" })
    }

    @Test
    fun widgetDataHelper_resolvesMascotMoodAndLabels() {
        assertEquals(R.drawable.mascot_dui_happy, EnziiWidgetDataHelper.resolveMascotDrawableRes(true, 5))
        assertEquals(R.drawable.mascot_dui_smart, EnziiWidgetDataHelper.resolveMascotDrawableRes(true, 1))
        assertEquals(R.drawable.mascot_dui_sleepy, EnziiWidgetDataHelper.resolveMascotDrawableRes(false, 4))
        assertEquals(R.drawable.mascot_dui_inquisitive, EnziiWidgetDataHelper.resolveMascotDrawableRes(false, 0))
        assertEquals("🔥 7 ngày", EnziiWidgetDataHelper.formatStreakText(7))
        assertEquals("12 từ chờ ôn", EnziiWidgetDataHelper.formatStatusText(12, false))
        assertEquals("Đã đạt mục tiêu", EnziiWidgetDataHelper.formatStatusText(0, true))
    }
}
