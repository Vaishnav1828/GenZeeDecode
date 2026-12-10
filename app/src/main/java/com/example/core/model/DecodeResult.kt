package com.example.core.model

data class DecodeResult(
    val originalText: String,
    val detectedTerms: List<DetectedTerm>,
    val plainEnglish: String,
    val overallConfidence: Int,
    val processingSource: String,
    /** What happened with the AI fallback for this result, so the UI can be honest about it. */
    val aiStatus: AiStatus = AiStatus.NOT_NEEDED
)

enum class AiStatus(val userMessage: String?) {
    /** Local knowledge was confident enough. Nothing left the device. */
    NOT_NEEDED(null),
    /** The message was sent to Gemini and the answer was validated. */
    USED("Explained with Gemini AI (this message was sent for interpretation)."),
    /** AI would help but the caller did not allow it (e.g. live typing). */
    SKIPPED(null),
    /** AI would help but no API key / proxy is configured. */
    NOT_CONFIGURED("Some parts are uncertain. AI help isn't set up, so this is the offline explanation."),
    /** AI would help but the device is offline or the request timed out. */
    OFFLINE("You're offline, so this is the offline explanation. Uncertain parts are marked."),
    /** Gemini is rate limiting requests. */
    RATE_LIMITED("AI is busy right now (rate limit). Showing the offline explanation."),
    /** Gemini answered with something we could not validate, or another error happened. */
    FAILED("AI couldn't give a reliable answer. Showing the offline explanation.")
}
