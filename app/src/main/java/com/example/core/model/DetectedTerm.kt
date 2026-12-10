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
    val example: String? = null,
    /** Other plausible readings, shown when the meaning is uncertain. */
    val alternativeMeanings: List<String> = emptyList(),
    /** Short phrase that can stand in for the term inside a plain-English sentence. */
    val inlineGloss: String? = null,
    /** Character offset of the match in the analysed text (-1 if unknown, e.g. AI results). */
    val startIndex: Int = -1
)
