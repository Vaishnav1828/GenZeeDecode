package com.example.core

import com.example.core.detection.SlangDetector
import com.example.core.model.ContextClassification
import com.example.core.model.ContextClassification.AMBIGUOUS
import com.example.core.model.ContextClassification.LITERAL
import com.example.core.model.ContextClassification.SLANG
import com.example.core.model.DetectedTerm
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Spec section 19, test groups A-D: literal vs informal meaning decided from the sentence.
 * A term missing from the detector output was classified LITERAL (literal uses are not shown).
 */
class ContextAwareDetectionTest {

    private val detector = SlangDetector(FakeLookup())

    private suspend fun termIn(sentence: String, term: String): DetectedTerm? =
        detector.detect(sentence).firstOrNull {
            it.originalMatchedText.equals(term, true) || it.term.equals(term, true)
        }

    private suspend fun classOf(sentence: String, term: String): ContextClassification =
        termIn(sentence, term)?.classification ?: LITERAL

    // ---- Group A: known expressions ---------------------------------------------------------

    @Test fun `NGL and FR are detected with their expansions`() = runTest {
        val terms = detector.detect("NGL that was fire FR.")
        val ngl = terms.first { it.term == "NGL" }
        val fr = terms.first { it.term == "FR" }
        assertEquals("Not Gonna Lie", ngl.fullForm)
        assertEquals("For Real", fr.fullForm)
        assertEquals(SLANG, classOf("NGL that was fire FR.", "fire"))
    }

    @Test fun `IDK and TBH are detected`() = runTest {
        val terms = detector.detect("IDK what happened TBH.")
        assertEquals("I Don't Know", terms.first { it.term == "IDK" }.fullForm)
        assertEquals("To Be Honest", terms.first { it.term == "TBH" }.fullForm)
    }

    // ---- Group B: literal vs informal -------------------------------------------------------

    @Test fun cooked() = runTest {
        assertEquals(LITERAL, classOf("I cooked dinner.", "cooked"))
        assertEquals(LITERAL, classOf("I cooked rice.", "cooked"))
        assertEquals(LITERAL, classOf("I cooked dinner for the family", "cooked"))
        val match = termIn("Bro cooked in that match 💀", "cooked")!!
        assertEquals(SLANG, match.classification)
        assertTrue(match.meaning, match.meaning.contains("amazingly"))
        val exam = termIn("I'm cooked after that exam.", "cooked") ?: termIn("I'm cooked after that exam.", "i'm cooked")
        assertNotNull(exam)
        assertNotEquals(LITERAL, exam!!.classification)
        assertTrue(exam.meaning, exam.meaning.contains("overwhelmed", true) || exam.meaning.contains("trouble", true))
    }

    @Test fun ate() = runTest {
        assertEquals(LITERAL, classOf("I ate breakfast.", "ate"))
        assertEquals(SLANG, classOf("She ate that performance.", "ate"))
        // "ate" must not be judged literal just because a word like "at" appears.
        assertEquals(SLANG, classOf("She ate at the show last night, left no crumbs", "ate"))
    }

    @Test fun tea() = runTest {
        assertEquals(LITERAL, classOf("The tea is hot.", "tea"))
        assertEquals(LITERAL, classOf("I drank green tea this morning", "tea"))
        val spill = detector.detect("Spill the tea.")
        assertTrue(spill.any { it.term.contains("tea", true) && it.classification == SLANG })
        // No beverage words does not automatically mean slang.
        assertEquals(AMBIGUOUS, classOf("I want tea", "tea"))
    }

    @Test fun cap() = runTest {
        assertEquals(LITERAL, classOf("The bottle cap is missing.", "cap"))
        assertEquals(SLANG, classOf("That's cap.", "cap"))
        assertTrue(detector.detect("No cap, that was the best day").any { it.term.equals("no cap", true) })
    }

    @Test fun fire() = runTest {
        assertEquals(LITERAL, classOf("The building is on fire.", "fire"))
        assertEquals(SLANG, classOf("That song is fire.", "fire"))
        assertEquals(LITERAL, classOf("Someone pulled the fire alarm", "fire"))
    }

    @Test fun sick() = runTest {
        assertEquals(LITERAL, classOf("I am sick today.", "sick"))
        assertEquals(SLANG, classOf("That trick was sick.", "sick"))
        // Not enough evidence for illness, and no strong slang cue either: never LITERAL-confident.
        assertNotEquals(LITERAL, classOf("That was sick.", "sick"))
    }

    @Test fun mid() = runTest {
        assertEquals(LITERAL, classOf("Let's meet mid-day", "mid"))
        assertEquals(SLANG, classOf("That movie was mid", "mid"))
    }

    @Test fun `ordinary words are not flagged without slang cues`() = runTest {
        assertEquals(LITERAL, classOf("I bet you can't do it", "bet"))
        assertEquals(LITERAL, classOf("She is giving a presentation tomorrow", "giving"))
        assertEquals(LITERAL, classOf("This class period is long", "period"))
        assertEquals(LITERAL, classOf("These shoes don't fit", "fit"))
        assertEquals(SLANG, classOf("Bet.", "bet"))
        assertEquals(SLANG, classOf("It's giving main character", "giving"))
    }

    @Test fun `cues from another sentence do not leak`() = runTest {
        val terms = detector.detect("I cooked dinner. Bro cooked in that match fr")
        val cooked = terms.filter { it.term.equals("cooked", true) }
        assertEquals(1, cooked.size)
        assertEquals(SLANG, cooked.single().classification)
    }

    // ---- Group C: ambiguous ------------------------------------------------------------------

    @Test fun `I'm cooked alone is ambiguous`() = runTest {
        val t = detector.detect("I'm cooked.").first { it.term.contains("cooked", true) }
        assertEquals(AMBIGUOUS, t.classification)
        assertTrue(t.alternativeMeanings.size >= 2)
    }

    // ---- Group D: emoji ------------------------------------------------------------------------

    @Test fun `skull after cooked is not literal death`() = runTest {
        val terms = detector.detect("Bro cooked 💀")
        assertEquals(SLANG, terms.first { it.term.equals("cooked", true) }.classification)
        val skull = terms.first { it.term == "💀" }
        assertEquals(SLANG, skull.classification)
        assertTrue(skull.meaning, skull.meaning.contains("not literal death"))
    }

    @Test fun `crying emoji after a hard exam means exaggerated despair`() = runTest {
        val sob = detector.detect("That exam destroyed me 😭").first { it.term == "😭" }
        assertTrue(sob.meaning, sob.meaning.contains("despair"))
    }

    // ---- Live typing ---------------------------------------------------------------------------

    @Test fun `live detection uses the current sentence`() = runTest {
        assertTrue(detector.detectLive("I cooked dinner").none { it.term.equals("cooked", true) })
        assertTrue(detector.detectLive("Bro cooked in that match").any { it.term.equals("cooked", true) })
        // A new sentence starts fresh.
        val live = detector.detectLive("NGL that was crazy FR. I cooked dinner")
        assertTrue(live.isEmpty())
        val ngl = detector.detectLive("NGL bro that was crazy FR")
        assertTrue(ngl.map { it.term }.containsAll(listOf("NGL", "FR")))
    }
}
