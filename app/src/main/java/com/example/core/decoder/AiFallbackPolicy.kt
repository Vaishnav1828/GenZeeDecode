package com.example.core.decoder

import com.example.core.context.ContextResolver
import com.example.core.model.ContextClassification
import com.example.core.model.DetectedTerm

/**
 * Decides whether Gemini is genuinely needed.
 *
 * Gemini is NOT called just because slang was found. It is called only when:
 *  - an expression is AMBIGUOUS, or its contextual confidence is below the threshold, or
 *  - a word looks like slang/abbreviation but isn't in the local dictionary.
 */
object AiFallbackPolicy {

    data class Decision(val needsAi: Boolean, val focusTerms: List<String>, val reason: String)

    fun decide(localTerms: List<DetectedTerm>, unknownTokens: List<String>): Decision {
        val uncertain = localTerms.filter {
            it.classification == ContextClassification.AMBIGUOUS || it.confidence < ContextResolver.CONFIDENT_THRESHOLD
        }
        val focus = (uncertain.map { it.originalMatchedText } + unknownTokens).distinct()
        return when {
            uncertain.isNotEmpty() && unknownTokens.isNotEmpty() -> Decision(true, focus, "uncertain_and_unknown_terms")
            uncertain.isNotEmpty() -> Decision(true, focus, "uncertain_terms")
            unknownTokens.isNotEmpty() -> Decision(true, focus, "unknown_terms")
            else -> Decision(false, emptyList(), "local_confident")
        }
    }
}
