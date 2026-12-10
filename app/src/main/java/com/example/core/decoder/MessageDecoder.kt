package com.example.core.decoder

import com.example.core.ai.GeminiAIClient
import com.example.core.cache.ResultCache
import com.example.core.database.SlangDao
import com.example.core.detection.SlangDetector
import com.example.core.model.ContextClassification
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import com.example.core.model.TermCategory
import com.example.core.preprocessing.TextNormalizer
import com.example.core.preprocessing.Tokenizer

class MessageDecoder(
    private val slangDao: SlangDao,
    private val slangDetector: SlangDetector = SlangDetector(slangDao)
) {

    /**
     * Decodes a message using local-first hybrid architecture:
     * 1. Checks cache
     * 2. Local Room DB + SlangDetector + ContextResolver
     * 3. AI Fallback for unknown terms or complex contextual smoothing if available
     * 4. Synthesizes plain English translation
     * 5. Caches and returns structured DecodeResult
     */
    suspend fun decodeMessage(rawText: String, allowAiFallback: Boolean = true): DecodeResult {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            return DecodeResult(
                originalText = rawText,
                detectedTerms = emptyList(),
                plainEnglish = "",
                overallConfidence = 100,
                processingSource = "empty_input"
            )
        }

        // 1. Check cache first
        ResultCache.getDecodeResult(trimmed)?.let {
            return it
        }

        // 2. Local-first detection
        val localDetected = slangDetector.detect(trimmed)
        var finalTerms = localDetected.toMutableList()
        var plainEnglish = generateLocalPlainEnglish(trimmed, localDetected)
        var processingSource = "local_database"

        // 3. AI Fallback (Requirement 12 & 13)
        // If AI is configured and enabled, and either we have ambiguous terms or user requested Explain
        if (allowAiFallback && GeminiAIClient.isConfigured()) {
            val hasAmbiguousOrContextual = finalTerms.any { 
                it.category == TermCategory.CONTEXTUAL_EXPRESSION || it.classification == ContextClassification.AMBIGUOUS 
            }
            // Check if there are potential unknown slang terms not in local database
            val unknownTokens = findPotentialUnknownTokens(trimmed, finalTerms)

            if (hasAmbiguousOrContextual || unknownTokens.isNotEmpty() || finalTerms.isNotEmpty()) {
                val aiResult = GeminiAIClient.decodeWithAI(trimmed, unknownTokens)
                if (aiResult.isSuccess) {
                    val aiData = aiResult.getOrNull()
                    if (aiData != null) {
                        if (!aiData.plainEnglish.isNullOrBlank()) {
                            plainEnglish = aiData.plainEnglish
                        }

                        // Merge AI detected unknown terms with local terms
                        for (aiTerm in aiData.terms) {
                            val alreadyExists = finalTerms.any { 
                                it.term.equals(aiTerm.term, ignoreCase = true) 
                            }
                            if (!alreadyExists) {
                                finalTerms.add(aiTerm)
                            }
                        }
                        processingSource = "hybrid_local_ai"
                    }
                }
            }
        }

        val overallConfidence = if (finalTerms.isEmpty()) {
            95
        } else {
            (finalTerms.map { it.confidence }.average()).toInt()
        }

        val result = DecodeResult(
            originalText = trimmed,
            detectedTerms = finalTerms,
            plainEnglish = plainEnglish,
            overallConfidence = overallConfidence,
            processingSource = processingSource
        )

        // Cache the result
        ResultCache.putDecodeResult(trimmed, result)

        return result
    }

    /**
     * Finds words in the sentence that look like potential internet slang or abbreviations
     * that were not caught in the local dictionary.
     */
    private fun findPotentialUnknownTokens(text: String, alreadyDetected: List<DetectedTerm>): List<String> {
        val detectedNames = alreadyDetected.map { it.term.lowercase() }.toSet()
        val tokens = Tokenizer.tokenize(text)

        val candidates = mutableListOf<String>()
        val commonEnglishWords = setOf(
            "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "with",
            "he", "she", "it", "they", "we", "you", "i", "is", "am", "are", "was", "were",
            "be", "been", "being", "have", "has", "had", "do", "does", "did", "why", "how",
            "what", "when", "where", "who", "whom", "that", "this", "these", "those", "my",
            "your", "his", "her", "their", "our", "just", "so", "very", "too", "not"
        )

        for (token in tokens) {
            val norm = token.normalizedText
            if (norm.length in 2..15 &&
                !commonEnglishWords.contains(norm) &&
                !detectedNames.contains(norm) &&
                norm.all { it.isLetter() }
            ) {
                // Check if uppercase abbreviation or unusual word
                if (token.rawText == token.rawText.uppercase() || norm.endsWith("ing") || norm.endsWith("ed") || norm.length <= 4) {
                    candidates.add(norm)
                }
            }
        }

        return candidates.take(3)
    }

    /**
     * Replaces detected slang in the message with natural plain English meanings
     * for offline mode and local generation.
     */
    private fun generateLocalPlainEnglish(text: String, terms: List<DetectedTerm>): String {
        if (terms.isEmpty()) return text

        var workingText = text

        // Replace common abbreviations and slang with friendly plain English phrases
        val replacements = mapOf(
            "ngl" to "honestly",
            "fr" to "for real",
            "idk" to "I don't know",
            "tbh" to "to be honest",
            "lmao" to "haha",
            "lol" to "haha",
            "lmfao" to "haha",
            "imo" to "in my opinion",
            "imho" to "in my opinion",
            "brb" to "I will be right back",
            "rn" to "right now",
            "btw" to "by the way",
            "istg" to "I swear",
            "smh" to "shaking my head in disbelief",
            "icymi" to "in case you missed it",
            "ong" to "honestly on god",
            "wdym" to "what do you mean",
            "no cap" to "no lie, seriously",
            "cooked" to "performed extremely well",
            "ate" to "did an amazing job",
            "slay" to "did fantastic",
            "rizz" to "charisma",
            "sus" to "suspicious",
            "mid" to "average",
            "delulu" to "delusional",
            "lowkey" to "kind of",
            "highkey" to "really",
            "touch grass" to "get some fresh air",
            "left on read" to "ignored the message",
            "caught in 4k" to "caught red-handed",
            "💀" to "(laughing out loud)",
            "😭" to "(crying with laughter)",
            "🤡" to "(acting silly)",
            "🫠" to "(overwhelmed)",
            "🗿" to "(speechless)"
        )

        for ((slang, replacement) in replacements) {
            val regex = Regex("(?i)\\b${Regex.escape(slang)}\\b")
            workingText = workingText.replace(regex, replacement)
            // Also replace emoji literally
            if (slang.any { !it.isLetterOrDigit() }) {
                workingText = workingText.replace(slang, replacement)
            }
        }

        // Clean up double spaces and capitalize first letter
        var result = workingText.replace(Regex("\\s+"), " ").trim()
        if (result.isNotEmpty()) {
            result = result.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }
        return result
    }
}
