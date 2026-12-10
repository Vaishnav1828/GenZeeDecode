package com.example.core.model

data class DecodeResult(
    val originalText: String,
    val detectedTerms: List<DetectedTerm>,
    val plainEnglish: String,
    val overallConfidence: Int,
    val processingSource: String
)
