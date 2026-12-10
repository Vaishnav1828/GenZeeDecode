package com.example.core.ai

import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import com.example.core.model.TermCategory
import com.example.core.preprocessing.EmojiProcessor
import com.example.core.preprocessing.TextNormalizer
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Parses and validates Gemini's answer. Nothing from the model is shown unless it passes here.
 *
 * - LITERAL / SLANG / AMBIGUOUS are preserved exactly; anything else becomes AMBIGUOUS
 *   (never silently SLANG).
 * - Terms that don't occur in the user's message are dropped (hallucination guard).
 * - Confidence accepts 0-1 or 0-100 and is clamped.
 * - Over-long strings are rejected.
 */
object GeminiResponseParser {

    private const val MAX_MEANING = 300
    private const val MAX_PLAIN = 1000
    private const val MAX_TERMS = 12

    /** Parses the raw HTTP body from generateContent. Throws [AiError.Malformed] on bad input. */
    fun parseGenerateContentBody(body: String, originalText: String): AIExplanationResult {
        val root = try { JSONObject(body) } catch (e: JSONException) { throw AiError.Malformed("body is not JSON") }

        root.optJSONObject("promptFeedback")?.optString("blockReason")?.takeIf { it.isNotBlank() }?.let {
            throw AiError.Malformed("request blocked ($it)")
        }
        val candidate = root.optJSONArray("candidates")?.optJSONObject(0)
            ?: throw AiError.Malformed("no candidates")
        val finish = candidate.optString("finishReason", "")
        if (finish == "SAFETY" || finish == "RECITATION" || finish == "PROHIBITED_CONTENT") {
            throw AiError.Malformed("answer blocked ($finish)")
        }
        val parts = candidate.optJSONObject("content")?.optJSONArray("parts")
            ?: throw AiError.Malformed("no content parts")
        val text = buildString {
            for (i in 0 until parts.length()) append(parts.optJSONObject(i)?.optString("text").orEmpty())
        }
        if (text.isBlank()) throw AiError.Malformed("empty answer")
        return parseModelJson(text, originalText)
    }

    /** Parses the JSON object the model was asked to produce. */
    fun parseModelJson(modelText: String, originalText: String): AIExplanationResult {
        val clean = modelText.trim()
            .removePrefix("```json").removePrefix("```JSON").removePrefix("```")
            .removeSuffix("```").trim()
        val data = try { JSONObject(clean) } catch (e: JSONException) { throw AiError.Malformed("answer is not JSON") }

        val termsArray: JSONArray? = data.optJSONArray("terms") ?: data.optJSONArray("detectedTerms")
        val haystack = originalText.lowercase().replace('’', '\'')
        val terms = mutableListOf<DetectedTerm>()
        if (termsArray != null) {
            for (i in 0 until minOf(termsArray.length(), MAX_TERMS)) {
                val item = termsArray.optJSONObject(i) ?: continue
                val term = item.optString("expression").ifBlank { item.optString("term") }.trim()
                val meaning = item.optString("meaning").trim()
                if (term.isEmpty() || meaning.isEmpty() || meaning.length > MAX_MEANING || term.length > 60) continue
                if (!occursIn(term, haystack)) continue

                val classification = parseClassification(item.optString("classification"))
                val alternatives = item.optJSONArray("alternatives")?.let { arr ->
                    (0 until arr.length()).mapNotNull { arr.optString(it).trim().takeIf { s -> s.isNotEmpty() && s.length <= MAX_MEANING } }
                }.orEmpty()

                terms.add(
                    DetectedTerm(
                        term = term,
                        originalMatchedText = term,
                        meaning = meaning,
                        fullForm = null,
                        category = TermCategory.fromString(item.optString("category", "unknown")),
                        classification = classification,
                        confidence = parseConfidence(item.opt("confidence")),
                        source = "gemini_ai",
                        alternativeMeanings = alternatives.take(3),
                        inlineGloss = null
                    )
                )
            }
        }

        val plain = listOf("plainEnglish", "explanation").firstNotNullOfOrNull { key ->
            if (data.has(key) && !data.isNull(key)) {
                data.optString(key).trim().takeIf { it.isNotEmpty() && it.length <= MAX_PLAIN }
            } else null
        }

        if (terms.isEmpty() && plain == null) throw AiError.Malformed("no usable terms or explanation")
        return AIExplanationResult(terms, plain)
    }

    fun parseClassification(value: String?): ContextClassification = when (value?.trim()?.uppercase()) {
        "LITERAL" -> ContextClassification.LITERAL
        "SLANG", "INFORMAL" -> ContextClassification.SLANG
        else -> ContextClassification.AMBIGUOUS
    }

    fun parseConfidence(raw: Any?): Int {
        val d = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.toDoubleOrNull()
            else -> null
        } ?: return 50
        val pct = if (d in 0.0..1.0) d * 100 else d
        return pct.toInt().coerceIn(0, 100)
    }

    private fun occursIn(term: String, haystack: String): Boolean {
        val t = term.lowercase().replace('\u2019', '\'')
        if (EmojiProcessor.containsEmoji(t)) return haystack.contains(t)
        val pattern = Regex("(?<![a-z0-9])${Regex.escape(t)}(?![a-z0-9])")
        // Also match elongated spellings the user typed ("frrr" for "fr").
        return pattern.containsMatchIn(haystack) ||
            pattern.containsMatchIn(TextNormalizer.normalizeRepeatedCharacters(haystack))
    }
}
