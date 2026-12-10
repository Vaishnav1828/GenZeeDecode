package com.example.core.ai

import com.example.core.model.DetectedTerm

data class AIExplanationResult(
    val terms: List<DetectedTerm>,
    val plainEnglish: String?
)

/** The AI fallback used by MessageDecoder. Gemini in production, a fake in tests. */
interface AiInterpreter {
    /** True when a key (debug) or a backend proxy URL (release) is configured. */
    fun isAvailable(): Boolean

    /**
     * Interprets [text]. [focusTerms] are the expressions local processing couldn't resolve.
     * Failures are returned as [AiError] inside the Result, never thrown.
     */
    suspend fun interpret(text: String, focusTerms: List<String>): Result<AIExplanationResult>
}

/** Typed failures so the keyboard can show an honest, specific message. */
sealed class AiError(message: String) : Exception(message) {
    class NotConfigured : AiError("AI is not configured")
    class Offline : AiError("No internet connection")
    class Timeout : AiError("AI request timed out")
    class RateLimited : AiError("AI rate limit reached")
    class Http(val code: Int) : AiError("AI service error $code")
    class Malformed(detail: String) : AiError("AI returned an invalid answer: $detail")
}
