package com.example.core

import com.example.core.ai.AIExplanationResult
import com.example.core.ai.AiError
import com.example.core.cache.ResultCache
import com.example.core.decoder.MessageDecoder
import com.example.core.model.AiStatus
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Spec section 18 items 1, 4, 6 and test groups A, C, E, F, G: when Gemini is (not) used. */
class MessageDecoderTest {

    private lateinit var ai: FakeAi
    private lateinit var decoder: MessageDecoder

    @Before fun setUp() {
        TestWords.ensureLoaded()
        ai = FakeAi()
        decoder = MessageDecoder(FakeLookup(), aiClient = ai, cache = ResultCache())
    }

    @Test fun `known slang alone never triggers Gemini`() = runTest {
        val r1 = decoder.decodeMessage("NGL that was fire FR.")
        val r2 = decoder.decodeMessage("IDK what happened TBH.")
        assertEquals(0, ai.calls.size)
        assertEquals(AiStatus.NOT_NEEDED, r1.aiStatus)
        assertEquals(AiStatus.NOT_NEEDED, r2.aiStatus)
        assertTrue(r2.plainEnglish, r2.plainEnglish.contains("I don't know"))
    }

    @Test fun `literal sentence with no slang does not call Gemini`() = runTest {
        val r = decoder.decodeMessage("I cooked dinner for my family after the match")
        assertEquals(0, ai.calls.size)
        assertTrue(r.detectedTerms.isEmpty())
    }

    @Test fun `ambiguous expression uses Gemini and keeps AMBIGUOUS`() = runTest {
        ai.response = { _, _ ->
            Result.success(
                AIExplanationResult(
                    listOf(DetectedTerm(term = "cooked", meaning = "Exhausted or in trouble", classification = ContextClassification.AMBIGUOUS, confidence = 60, source = "gemini_ai")),
                    "The speaker is either exhausted or in trouble."
                )
            )
        }
        val r = decoder.decodeMessage("I'm cooked.")
        assertEquals(1, ai.calls.size)
        assertEquals(AiStatus.USED, r.aiStatus)
        val cooked = r.detectedTerms.first { it.term.contains("cooked", true) }
        assertEquals(ContextClassification.AMBIGUOUS, cooked.classification)
    }

    @Test fun `unknown new slang uses Gemini, ordinary words do not`() = runTest {
        decoder.decodeMessage("that party was zorptastic fr")
        assertEquals(1, ai.calls.size)
        assertTrue(ai.calls.single().second.contains("zorptastic"))

        decoder.decodeMessage("We went to the market with my friends yesterday")
        assertEquals(1, ai.calls.size)
    }

    @Test fun `live detection never calls Gemini`() = runTest {
        decoder.detectLive("I'm cooked")
        decoder.detectLive("that party was zorptastic")
        assertEquals(0, ai.calls.size)
    }

    @Test fun `offline failure falls back to local result and is not cached`() = runTest {
        ai.response = { _, _ -> Result.failure(AiError.Offline()) }
        val r = decoder.decodeMessage("I'm cooked fr")
        assertEquals(AiStatus.OFFLINE, r.aiStatus)
        assertTrue(r.detectedTerms.any { it.term == "FR" })
        decoder.decodeMessage("I'm cooked fr")
        assertEquals("offline results must not be cached", 2, ai.calls.size)
    }

    @Test fun `AI not configured reports it honestly`() = runTest {
        ai.available = false
        val r = decoder.decodeMessage("I'm cooked.")
        assertEquals(AiStatus.NOT_CONFIGURED, r.aiStatus)
        assertEquals(0, ai.calls.size)
    }

    @Test fun `confident local meaning is not overwritten by AI`() = runTest {
        ai.response = { _, _ ->
            Result.success(AIExplanationResult(listOf(DetectedTerm(term = "NGL", meaning = "WRONG", classification = ContextClassification.LITERAL, confidence = 99)), null))
        }
        // zorptastic forces an AI call; NGL is known and confident locally.
        val r = decoder.decodeMessage("NGL that was zorptastic")
        assertEquals(1, ai.calls.size)
        assertEquals("Not Gonna Lie", r.detectedTerms.first { it.term == "NGL" }.fullForm)
        assertFalse(r.detectedTerms.any { it.meaning == "WRONG" })
    }

    @Test fun `cache never reuses a meaning across different sentences`() = runTest {
        val slang = decoder.decodeMessage("Bro cooked in that match", allowAiFallback = false)
        val literal = decoder.decodeMessage("I cooked dinner", allowAiFallback = false)
        assertTrue(slang.detectedTerms.any { it.term.equals("cooked", true) })
        assertTrue(literal.detectedTerms.none { it.term.equals("cooked", true) })
        val again = decoder.decodeMessage("Bro cooked in that match", allowAiFallback = false)
        assertEquals("cache", again.processingSource)
    }

    @Test fun `local plain English follows the contextual meaning`() = runTest {
        val r = decoder.decodeMessage("Bro really ate and left no crumbs 💀 NGL that was fire.", allowAiFallback = false)
        assertTrue(r.plainEnglish, r.plainEnglish.contains("amazing"))
        assertTrue(r.plainEnglish, r.plainEnglish.contains("honestly"))
        assertFalse("original message must be unchanged", r.originalText.contains("honestly"))

        val literal = decoder.decodeMessage("I cooked dinner", allowAiFallback = false)
        assertEquals("I cooked dinner", literal.plainEnglish)
    }
}
