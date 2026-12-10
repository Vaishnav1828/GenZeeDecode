package com.example.core.model

data class DetectedTerm(
    val term: String,
    val originalMatchedText: String = term,
    val meaning: String,
    val fullForm: String? = null,
    val category: TermCategory = TermCategory.GEN_Z_EXPRESSION,
    val classification: ContextClassification = ContextClassification.SLANG,
    val confidence: Int = 95, // 0 - 100
    val source: String = "local_database", // local_database, context_resolver, gemini_ai, cache
    val literalMeaning: String? = null,
    val example: String? = null
)
