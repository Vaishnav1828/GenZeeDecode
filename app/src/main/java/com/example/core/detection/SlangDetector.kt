package com.example.core.detection

import com.example.core.context.ContextResolver
import com.example.core.database.SlangDao
import com.example.core.database.SlangEntry
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm
import com.example.core.model.TermCategory
import com.example.core.preprocessing.TextNormalizer
import com.example.core.preprocessing.Tokenizer

import java.util.concurrent.ConcurrentHashMap
import java.util.Collections

class SlangDetector(private val slangDao: SlangDao) {

    // Fast in-memory cache for O(1) live keystroke lookups
    private val memoryCache = ConcurrentHashMap<String, SlangEntry>()
    private val negativeCache = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())

    private suspend fun getCachedOrFetch(normalized: String): SlangEntry? {
        if (negativeCache.contains(normalized)) return null
        val cached = memoryCache[normalized]
        if (cached != null) return cached

        val fromDb = slangDao.findByNormalizedTerm(normalized)
        if (fromDb != null) {
            memoryCache[normalized] = fromDb
            return fromDb
        } else {
            if (negativeCache.size < 3000) {
                negativeCache.add(normalized)
            }
            return null
        }
    }

    /**
     * Detects slang in a piece of text (single word or full message).
     * Disambiguates literal vs slang context and removes redundant duplicates.
     */
    suspend fun detect(text: String): List<DetectedTerm> {
        if (text.isBlank()) return emptyList()

        // 1. Tokenize into multi-word phrases and individual tokens
        val tokens = Tokenizer.extractPhrasesAndTokens(text)
        if (tokens.isEmpty()) return emptyList()

        val detectedList = mutableListOf<DetectedTerm>()
        val seenNormalizedTerms = mutableSetOf<String>()
        val allNormalizedWords = tokens.map { it.normalizedText }

        for ((index, token) in tokens.withIndex()) {
            val normalized = token.normalizedText
            if (normalized.isBlank()) continue

            // Check if already detected to avoid duplicates (Req 15)
            if (seenNormalizedTerms.contains(normalized)) {
                continue
            }

            // Lookup in Room database via fast cache
            val entry: SlangEntry? = getCachedOrFetch(normalized)

            if (entry != null) {
                // Perform Context Analysis (Req 11)
                val contextResult = ContextResolver.analyzeContext(
                    term = entry.term,
                    normalizedTerm = entry.normalizedTerm,
                    fullSentence = text,
                    tokenIndex = index,
                    allTokens = allNormalizedWords,
                    defaultGenZMeaning = entry.genZMeaning,
                    literalMeaning = entry.literalMeaning
                )

                // Only include if classified as SLANG or AMBIGUOUS (filter out pure LITERAL uses like "I cooked dinner")
                if (contextResult.isSlang || contextResult.classification != ContextClassification.LITERAL) {
                    val detected = DetectedTerm(
                        term = entry.term,
                        originalMatchedText = token.rawText,
                        meaning = contextResult.contextualMeaning,
                        fullForm = entry.fullForm,
                        category = entry.toTermCategory(),
                        classification = contextResult.classification,
                        confidence = (entry.confidence * 100).toInt().coerceAtMost(contextResult.confidence),
                        source = "local_database",
                        literalMeaning = entry.literalMeaning,
                        example = entry.examples
                    )
                    detectedList.add(detected)
                    seenNormalizedTerms.add(normalized)
                }
            } else if (token.isEmoji) {
                // Unknown emoji - skip unless in DB
            }
        }

        return detectedList
    }

    /**
     * Fast live typing detector for the word currently being typed at cursor.
     */
    suspend fun detectSingleTerm(rawWord: String): DetectedTerm? {
        val normalized = TextNormalizer.normalizeToken(rawWord)
        if (normalized.isBlank()) return null

        val entry = getCachedOrFetch(normalized) ?: return null

        return DetectedTerm(
            term = entry.term,
            originalMatchedText = rawWord,
            meaning = entry.genZMeaning,
            fullForm = entry.fullForm,
            category = entry.toTermCategory(),
            classification = ContextClassification.SLANG,
            confidence = (entry.confidence * 100).toInt(),
            source = "local_database",
            literalMeaning = entry.literalMeaning,
            example = entry.examples
        )
    }
}
