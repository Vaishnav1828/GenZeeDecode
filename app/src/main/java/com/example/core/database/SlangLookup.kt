package com.example.core.database

/**
 * Read-only view of the local expression dictionary used by the decoding pipeline.
 *
 * [SlangRepository] is the production implementation (Room + in-memory cache). Keeping the decoder
 * behind this small interface means the pipeline never touches the DAO directly and can be unit
 * tested on the JVM with an in-memory fake.
 */
interface SlangLookup {
    /** Finds the entry whose normalized term equals [normalizedTerm], or null. */
    suspend fun find(normalizedTerm: String): SlangEntry?

    /** Batch lookup, keyed by normalized term. Missing terms are simply absent from the map. */
    suspend fun findAll(normalizedTerms: Collection<String>): Map<String, SlangEntry>

    /** All multi-word expressions in the dictionary (e.g. "spill the tea"), lowercase. */
    suspend fun multiWordPhrases(): List<String>
}
