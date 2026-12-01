package com.enziidict.app.core.model

import com.enziidict.app.core.database.DailyQuestType
import com.enziidict.app.core.database.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningGoalModelsTest {

    @Test
    fun learningGoalTrack_mapsLevelsAndFallbackSafely() {
        assertEquals(LearningGoalTrack.COMMUNICATION_B1_B2, LearningGoalTrack.fromNameOrDefault(null))
        assertEquals(LearningGoalTrack.COMMUNICATION_B1_B2, LearningGoalTrack.fromNameOrDefault("UNKNOWN"))
        assertEquals(LearningGoalTrack.IELTS, LearningGoalTrack.fromNameOrDefault("IELTS"))
        assertTrue(LearningGoalTrack.IELTS.isHighLevel)
        assertTrue(LearningGoalTrack.TOEIC.isHighLevel)
        assertTrue(LearningGoalTrack.ACADEMIC_C1_C2.isHighLevel)
        assertFalse(LearningGoalTrack.FOUNDATION_A1_A2.isHighLevel)
        assertEquals(listOf("A1", "A2"), LearningGoalTrack.FOUNDATION_A1_A2.levelCodes)
    }

    @Test
    fun dailyGoalCalculations_scaleWithCommitment() {
        assertEquals(5, LearningGoalDefaults.recommendedCardsForMinutes(5))
        assertEquals(10, LearningGoalDefaults.recommendedCardsForMinutes(10))
        assertEquals(15, LearningGoalDefaults.recommendedCardsForMinutes(15))
        assertEquals(30, LearningGoalDefaults.recommendedCardsForMinutes(30))

        val xpLight = LearningGoalDefaults.dailyXpGoalFor(studyMinutes = 5, dailyCards = 5)
        val xpMedium = LearningGoalDefaults.dailyXpGoalFor(studyMinutes = 15, dailyCards = 15)
        val xpIntense = LearningGoalDefaults.dailyXpGoalFor(studyMinutes = 30, dailyCards = 30)
        assertTrue(xpLight in 30..200)
        assertTrue(xpMedium > xpLight)
        assertTrue(xpIntense > xpMedium)
    }

    @Test
    fun dailyQuests_syncWithCustomCardAndMinuteTargets() {
        val quests = StreakCalculator.buildDailyQuests(
            todayLog = null,
            dailyCardsTarget = 20,
            dailyMinutesTarget = 15
        )
        val srsQuest = quests.first { it.type == DailyQuestType.SRS_REVIEW }
        val speakingQuest = quests.first { it.type == DailyQuestType.SPEAKING }
        assertEquals(20, srsQuest.target)
        assertTrue(srsQuest.title.contains("20"))
        assertEquals(3, speakingQuest.target)
        assertTrue(speakingQuest.title.contains("3"))
    }
}
