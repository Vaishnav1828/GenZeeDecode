package com.example.core

import com.example.core.ai.AiError
import com.example.core.ai.GeminiResponseParser
import com.example.core.model.ContextClassification
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Spec 18.6: classifications preserved, responses validated, malformed answers rejected. */
class GeminiResponseParserTest {

    private fun wrap(modelJson: String, finishReason: String = "STOP") = JSONObject().put(
        "candidates", JSONArray().put(
            JSONObject()
                .put("finishReason", finishReason)
                .put("content", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", modelJson))))
        )
    ).toString()

    @Test fun `AMBIGUOUS stays AMBIGUOUS and confidence 0-1 is scaled`() {
        val body = wrap("""{"terms":[{"expression":"cooked","classification":"AMBIGUOUS","meaning":"tired or in trouble","alternatives":["tired","in trouble"],"confidence":0.62}],"plainEnglish":"They might be tired or in trouble."}""")
        val r = GeminiResponseParser.parseGenerateContentBody(body, "I'm cooked")
        val t = r.terms.single()
        assertEquals(ContextClassification.AMBIGUOUS, t.classification)
        assertEquals(62, t.confidence)
        assertEquals(listOf("tired", "in trouble"), t.alternativeMeanings)
    }

    @Test fun `unknown classification becomes AMBIGUOUS, never SLANG`() {
        val r = GeminiResponseParser.parseModelJson("""{"terms":[{"term":"fr","classification":"MAYBE","meaning":"for real","confidence":90}]}""", "ok fr")
        assertEquals(ContextClassification.AMBIGUOUS, r.terms.single().classification)
        assertEquals(ContextClassification.LITERAL, GeminiResponseParser.parseClassification("literal"))
    }

    @Test fun `terms not in the message are dropped`() {
        val r = GeminiResponseParser.parseModelJson(
            """{"terms":[{"expression":"rizz","classification":"SLANG","meaning":"charm","confidence":0.9},{"expression":"fr","classification":"SLANG","meaning":"for real","confidence":0.9}],"plainEnglish":"x"}""",
            "that was crazy frrr"
        )
        assertEquals(listOf("fr"), r.terms.map { it.term })
    }

    @Test fun `code fences are tolerated`() {
        val r = GeminiResponseParser.parseModelJson("```json\n{\"plainEnglish\":\"hi\"}\n```", "hey")
        assertEquals("hi", r.plainEnglish)
    }

    @Test(expected = AiError.Malformed::class) fun `non JSON answer is rejected`() {
        GeminiResponseParser.parseGenerateContentBody(wrap("sorry I can't"), "x")
    }

    @Test(expected = AiError.Malformed::class) fun `safety block is rejected`() {
        GeminiResponseParser.parseGenerateContentBody(wrap("{}", finishReason = "SAFETY"), "x")
    }

    @Test(expected = AiError.Malformed::class) fun `empty answer is rejected`() {
        GeminiResponseParser.parseModelJson("""{"terms":[]}""", "x")
    }

    @Test fun `confidence parsing`() {
        assertEquals(94, GeminiResponseParser.parseConfidence(0.94))
        assertEquals(94, GeminiResponseParser.parseConfidence(94))
        assertEquals(100, GeminiResponseParser.parseConfidence(250))
        assertEquals(50, GeminiResponseParser.parseConfidence("high"))
        assertTrue(GeminiResponseParser.parseConfidence(null) in 0..100)
    }
}
