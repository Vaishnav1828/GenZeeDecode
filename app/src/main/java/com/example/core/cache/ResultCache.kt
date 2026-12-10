package com.example.core.cache

import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm

/**
 * Small in-memory LRU cache with expiry.
 *
 * Keys always include the normalized *sentence*, never just a word, so "cooked = did amazingly"
 * from "Bro cooked in that match" can never be reused for "I cooked dinner".
 * Nothing is written to disk, so private messages are not retained after the process ends.
 */
class ResultCache(
    private val maxEntries: Int = 200,
    private val ttlMillis: Long = 30 * 60 * 1000L,
    private val clock: () -> Long = System::currentTimeMillis
) {
    private data class Entry<T>(val value: T, val storedAt: Long)

    private val decodeCache = object : LinkedHashMap<String, Entry<DecodeResult>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry<DecodeResult>>?) = size > maxEntries
    }
    private val liveCache = object : LinkedHashMap<String, Entry<List<DetectedTerm>>>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry<List<DetectedTerm>>>?) = size > maxEntries
    }

    @Volatile var cacheHits: Long = 0
        private set
    @Volatile var cacheMisses: Long = 0
        private set

    @Synchronized
    fun getDecodeResult(key: String): DecodeResult? {
        val hit = decodeCache[key]?.takeIf { clock() - it.storedAt <= ttlMillis }
        if (hit == null) { decodeCache.remove(key); cacheMisses++; return null }
        cacheHits++
        return hit.value.copy(processingSource = "cache")
    }

    @Synchronized
    fun putDecodeResult(key: String, result: DecodeResult) {
        decodeCache[key] = Entry(result, clock())
    }

    @Synchronized
    fun getLiveTerms(sentenceKey: String): List<DetectedTerm>? {
        val hit = liveCache[sentenceKey]?.takeIf { clock() - it.storedAt <= ttlMillis }
        if (hit == null) { liveCache.remove(sentenceKey); return null }
        return hit.value
    }

    @Synchronized
    fun putLiveTerms(sentenceKey: String, terms: List<DetectedTerm>) {
        liveCache[sentenceKey] = Entry(terms, clock())
    }

    @Synchronized
    fun clear() {
        decodeCache.clear()
        liveCache.clear()
        cacheHits = 0
        cacheMisses = 0
    }

    @Synchronized
    fun getStats(): String {
        val total = cacheHits + cacheMisses
        val hitRate = if (total > 0) (cacheHits * 100 / total) else 0
        return "Cached items: ${decodeCache.size + liveCache.size} | Hits: $cacheHits | Hit rate: $hitRate%"
    }

    companion object {
        /** Process-wide cache shared by the keyboard and the app screens. */
        val shared = ResultCache()

        /** Normalizes a message into a cache key: same meaning-relevant text → same key. */
        fun keyFor(text: String, mode: String): String =
            mode + "::" + text.trim().lowercase()
                .replace('’', '\'')
                .replace(Regex("\\s+"), " ")
    }
}
