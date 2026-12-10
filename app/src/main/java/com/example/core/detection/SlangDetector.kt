package com.example.core.detection

import com.example.core.context.ContextAnalysisResult
import com.example.core.context.ContextResolver
import com.example.core.database.SlangEntry
import com.example.core.database.SlangLookup
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import com.example.core.preprocessing.Tokenizer

/**
 * Finds known expressions in text and resolves what each one means *in its sentence*.
 *
 * All database access goes through [SlangLookup] (the repository), never the DAO.
 */
class SlangDetector(private val lookup: SlangLookup) {

    /**
     * Detects expressions in a whole message. LITERAL uses ("I cooked dinner") are left out;
     * SLANG and AMBIGUOUS uses are returned in the order they appear.
     */
    suspend fun detect(text: String): List<DetectedTerm> {
        if (text.isBlank()) return emptyList()
        val source = Tokenizer.normalizeApostrophes(text)
        val phrases = lookup.multiWordPhrases()

        val detected = mutableListOf<DetectedTerm>()
        val seen = mutableSetOf<String>()

        for ((offset, sentence) in Tokenizer.splitSentences(source)) {
            // Only phrases that exist in the dictionary: an unknown phrase token would hide the
            // known words inside it.
            val tokens = Tokenizer.extractPhrasesAndTokens(sentence, phrases, includeBuiltInPhrases = false)
            if (tokens.isEmpty()) continue
            val normalized = tokens.map { it.normalizedText }
            val entries = lookup.findAll(normalized)

            for ((index, token) in tokens.withIndex()) {
                val entry = entries[token.normalizedText] ?: continue
                if (token.normalizedText in seen) continue

                val analysis = ContextResolver.analyzeContext(
                    term = entry.term,
                    normalizedTerm = entry.normalizedTerm,
                    fullSentence = sentence,
                    tokenIndex = index,
                    allTokens = normalized,
                    defaultGenZMeaning = entry.genZMeaning,
                    literalMeaning = entry.literalMeaning,
                    rawToken = token.rawText,
                    category = entry.category
                )
                if (analysis.classification == ContextClassification.LITERAL) continue

                detected.add(toDetectedTerm(entry, token.rawText, analysis, offset + token.startIndex))
                seen.add(token.normalizedText)
            }
        }
        return detected
    }

    /**
     * Live-typing detection. Looks at the sentence currently being typed (not just the last word),
     * so "I cooked dinner" shows nothing while "Bro cooked in that match" shows the slang meaning.
     *
     * @param textBeforeCursor text before the cursor (the IME passes at most a few hundred chars)
     * @return up to [maxTerms] terms, most recently typed first
     */
    suspend fun detectLive(textBeforeCursor: String, maxTerms: Int = 3): List<DetectedTerm> {
        val sentence = currentSentence(textBeforeCursor) ?: return emptyList()
        return detect(sentence).sortedByDescending { it.startIndex }.take(maxTerms)
    }

    private fun toDetectedTerm(
        entry: SlangEntry,
        rawText: String,
        analysis: ContextAnalysisResult,
        startIndex: Int
    ): DetectedTerm {
        val isAbbreviation = entry.category.equals("abbreviation", ignoreCase = true)
        val fullForm = when {
            isAbbreviation && analysis.classification == ContextClassification.SLANG -> entry.fullForm
            analysis.senseResolved -> null // the contextual meaning is more accurate than a fixed label
            else -> entry.fullForm
        }
        val gloss = analysis.inlineGloss
            ?: InlineGlosses.forTerm(entry.normalizedTerm)
            ?: if (isAbbreviation) entry.fullForm?.lowercase() else null

        return DetectedTerm(
            term = entry.term,
            originalMatchedText = rawText,
            meaning = analysis.contextualMeaning,
            fullForm = fullForm,
            category = entry.toTermCategory(),
            classification = analysis.classification,
            confidence = minOf((entry.confidence * 100).toInt(), analysis.confidence),
            source = if (analysis.senseResolved) "context_resolver" else "local_database",
            literalMeaning = entry.literalMeaning,
            example = entry.examples,
            alternativeMeanings = analysis.alternativeMeanings,
            inlineGloss = gloss,
            startIndex = startIndex
        )
    }

    companion object {
        private const val LIVE_WINDOW = 200

        /** The last non-blank sentence in the text before the cursor (bounded to [LIVE_WINDOW] chars). */
        fun currentSentence(textBeforeCursor: String): String? {
            val window = textBeforeCursor.takeLast(LIVE_WINDOW)
            if (window.isBlank()) return null
            return Tokenizer.splitSentences(window).lastOrNull()?.second?.takeIf { it.isNotBlank() }
        }
    }
}
