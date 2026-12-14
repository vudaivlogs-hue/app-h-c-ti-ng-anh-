package com.enziidict.app.feature.srs

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashcardRecallValidatorTest {

    @Test
    fun englishTypingAndCopyModes_matchCaseInsensitiveAndTrimmed() {
        listOf(FlashcardRecallMode.TYPE_ENGLISH, FlashcardRecallMode.COPY_ENGLISH).forEach { mode ->
            assertTrue(
                FlashcardRecallValidator.evaluate(
                    mode = mode,
                    userInput = "  Resilient! ",
                    targetWordEn = "resilient",
                    targetMeaningVi = "kiên cường, bền bỉ"
                ).isMatch
            )
            assertTrue(
                FlashcardRecallValidator.evaluate(
                    mode = mode,
                    userInput = "don’t",
                    targetWordEn = "don't",
                    targetMeaningVi = "đừng"
                ).isMatch
            )
            assertFalse(
                FlashcardRecallValidator.evaluate(
                    mode = mode,
                    userInput = "resilience",
                    targetWordEn = "resilient",
                    targetMeaningVi = "kiên cường"
                ).isMatch
            )
            assertFalse(
                FlashcardRecallValidator.evaluate(
                    mode = mode,
                    userInput = "   ",
                    targetWordEn = "resilient",
                    targetMeaningVi = "kiên cường"
                ).isMatch
            )
        }
    }

    @Test
    fun translateViMode_acceptsWithAndWithoutDiacriticsAcrossClauses() {
        val meaning = "kiên cường, bền bỉ (tinh thần); hồi phục nhanh"

        assertTrue(
            FlashcardRecallValidator.evaluate(
                mode = FlashcardRecallMode.TRANSLATE_VI,
                userInput = "Kiên cường",
                targetWordEn = "resilient",
                targetMeaningVi = meaning
            ).isMatch
        )
        assertTrue(
            FlashcardRecallValidator.evaluate(
                mode = FlashcardRecallMode.TRANSLATE_VI,
                userInput = "ben bi",
                targetWordEn = "resilient",
                targetMeaningVi = meaning
            ).isMatch
        )
        assertTrue(
            FlashcardRecallValidator.evaluate(
                mode = FlashcardRecallMode.TRANSLATE_VI,
                userInput = "hoi phuc nhanh",
                targetWordEn = "resilient",
                targetMeaningVi = meaning
            ).isMatch
        )
        assertFalse(
            FlashcardRecallValidator.evaluate(
                mode = FlashcardRecallMode.TRANSLATE_VI,
                userInput = "a",
                targetWordEn = "resilient",
                targetMeaningVi = meaning
            ).isMatch
        )
        assertFalse(
            FlashcardRecallValidator.evaluate(
                mode = FlashcardRecallMode.TRANSLATE_VI,
                userInput = "nhanh chong",
                targetWordEn = "resilient",
                targetMeaningVi = meaning
            ).isMatch
        )
    }

    @Test
    fun buildMaskedHint_returnsMaskedAndFullAnswersProperly() {
        val maskedEn = FlashcardRecallValidator.buildMaskedHint(
            mode = FlashcardRecallMode.TYPE_ENGLISH,
            targetWordEn = "resilient",
            targetMeaningVi = "kiên cường",
            revealFull = false
        )
        assertTrue(maskedEn.startsWith("Gợi ý: r ") && maskedEn.endsWith(" t"))

        val fullEn = FlashcardRecallValidator.buildMaskedHint(
            mode = FlashcardRecallMode.TYPE_ENGLISH,
            targetWordEn = "resilient",
            targetMeaningVi = "kiên cường",
            revealFull = true
        )
        assertTrue(fullEn.contains("resilient"))

        val maskedVi = FlashcardRecallValidator.buildMaskedHint(
            mode = FlashcardRecallMode.TRANSLATE_VI,
            targetWordEn = "resilient",
            targetMeaningVi = "kiên cường, bền bỉ",
            revealFull = false
        )
        assertTrue(maskedVi.contains("kiên") && maskedVi.endsWith("..."))
    }
}
