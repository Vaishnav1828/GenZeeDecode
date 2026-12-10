package com.example.core.context

import com.example.core.model.ContextClassification
import com.example.core.preprocessing.TextNormalizer

data class ContextAnalysisResult(
    val classification: ContextClassification,
    val confidence: Int,
    val contextualMeaning: String,
    val isSlang: Boolean
)

object ContextResolver {

    /**
     * Analyzes a term in the context of the full sentence or surrounding tokens.
     */
    fun analyzeContext(
        term: String,
        normalizedTerm: String,
        fullSentence: String,
        tokenIndex: Int,
        allTokens: List<String>,
        defaultGenZMeaning: String,
        literalMeaning: String?
    ): ContextAnalysisResult {
        val lowerSentence = fullSentence.lowercase()

        return when (normalizedTerm) {
            "cooked" -> {
                // Food context words -> literal
                val foodKeywords = listOf(
                    "dinner", "lunch", "breakfast", "meal", "food", "pasta", "chicken",
                    "rice", "meat", "soup", "vegetables", "stove", "oven", "kitchen",
                    "chef", "recipe", "steak", "potatoes", "salmon", "egg", "eggs", "oil"
                )
                val hasFoodContext = foodKeywords.any { lowerSentence.contains(it) }

                // Slang indicators: "bro cooked", "he cooked", "in that match", "cooked fr", "let him cook", "i'm cooked", "we are cooked"
                val slangPhrases = listOf(
                    "bro", "in that", "match", "beat", "fr", "ngl", "skull", "let him cook",
                    "we are cooked", "i'm cooked", "im cooked", "you're cooked", "he cooked",
                    "she cooked", "they cooked", "blud", "game", "clutch", "fire"
                )
                val hasSlangContext = slangPhrases.any { lowerSentence.contains(it) }

                if (hasFoodContext && !hasSlangContext) {
                    ContextAnalysisResult(
                        classification = ContextClassification.LITERAL,
                        confidence = 92,
                        contextualMeaning = literalMeaning ?: "Prepared food with heat",
                        isSlang = false
                    )
                } else if (hasSlangContext) {
                    val meaning = if (lowerSentence.contains("we are cooked") || lowerSentence.contains("im cooked") || lowerSentence.contains("i'm cooked")) {
                        "Doomed, in deep trouble, or ruined"
                    } else {
                        "Performed extremely well / succeeded brilliantly"
                    }
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 94,
                        contextualMeaning = meaning,
                        isSlang = true
                    )
                } else {
                    // Ambiguous, but if sentence contains typical casual conversational slang
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 78,
                        contextualMeaning = defaultGenZMeaning,
                        isSlang = true
                    )
                }
            }

            "cap", "capping" -> {
                val hatKeywords = listOf("baseball cap", "wearing a cap", "wore a cap", "hat", "head", "bottle cap", "pen cap", "lens cap")
                val hasHatContext = hatKeywords.any { lowerSentence.contains(it) }

                val slangKeywords = listOf("no cap", "that's cap", "thats cap", "stop capping", "is capping", "straight cap", "pure cap", "bro", "fr", "ngl")
                val hasSlangContext = slangKeywords.any { lowerSentence.contains(it) }

                if (hasHatContext && !hasSlangContext) {
                    ContextAnalysisResult(
                        classification = ContextClassification.LITERAL,
                        confidence = 95,
                        contextualMeaning = literalMeaning ?: "A head covering or bottle lid",
                        isSlang = false
                    )
                } else {
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 94,
                        contextualMeaning = "Lying, falsehood, or exaggeration",
                        isSlang = true
                    )
                }
            }

            "ate" -> {
                val foodKeywords = listOf("dinner", "lunch", "breakfast", "meal", "food", "pizza", "burger", "apples", "cake", "bread", "restaurant", "at")
                val hasFoodContext = foodKeywords.any { lowerSentence.contains(it) }
                val slangPhrases = listOf("she ate", "he ate", "ate that", "left no crumbs", "ate down", "slay", "outfit", "routine", "fit", "performance")
                val hasSlangContext = slangPhrases.any { lowerSentence.contains(it) }

                if (hasFoodContext && !hasSlangContext) {
                    ContextAnalysisResult(
                        classification = ContextClassification.LITERAL,
                        confidence = 94,
                        contextualMeaning = literalMeaning ?: "Consumed food",
                        isSlang = false
                    )
                } else if (hasSlangContext) {
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 93,
                        contextualMeaning = "Did an outstanding, flawless job (ate and left no crumbs)",
                        isSlang = true
                    )
                } else {
                    ContextAnalysisResult(
                        classification = ContextClassification.AMBIGUOUS,
                        confidence = 65,
                        contextualMeaning = "Could be literal (ate food) or Gen-Z slang (did amazing)",
                        isSlang = false
                    )
                }
            }

            "tea" -> {
                val beverageKeywords = listOf("cup of tea", "hot tea", "iced tea", "green tea", "drinking tea", "sip tea", "tea bag", "lemon tea")
                val hasBeverage = beverageKeywords.any { lowerSentence.contains(it) }
                val slangTea = listOf("spill the tea", "what's the tea", "whats the tea", "spilled the tea", "drama", "gossip")
                val hasSlang = slangTea.any { lowerSentence.contains(it) }

                if (hasBeverage && !hasSlang) {
                    ContextAnalysisResult(
                        classification = ContextClassification.LITERAL,
                        confidence = 95,
                        contextualMeaning = literalMeaning ?: "Brewed tea beverage",
                        isSlang = false
                    )
                } else {
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 93,
                        contextualMeaning = "Gossip, drama, or juicy insider information",
                        isSlang = true
                    )
                }
            }

            "mid" -> {
                val literalTime = listOf("mid-day", "mid day", "mid year", "mid-year", "mid-term", "mid term", "mid 20s", "mid 30s")
                val isLiteral = literalTime.any { lowerSentence.contains(it) }
                if (isLiteral) {
                    ContextAnalysisResult(
                        classification = ContextClassification.LITERAL,
                        confidence = 90,
                        contextualMeaning = "Middle portion",
                        isSlang = false
                    )
                } else {
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = 95,
                        contextualMeaning = defaultGenZMeaning,
                        isSlang = true
                    )
                }
            }

            else -> {
                // Default: Most entries in slang database (abbreviations, slang phrases, emojis) are inherently slang
                ContextAnalysisResult(
                    classification = ContextClassification.SLANG,
                    confidence = 95,
                    contextualMeaning = defaultGenZMeaning,
                    isSlang = true
                )
            }
        }
    }
}
