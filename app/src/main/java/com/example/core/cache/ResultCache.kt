package com.example.core.cache

import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import java.util.concurrent.ConcurrentHashMap

object ResultCache {

    private const val MAX_ENTRIES = 200

    private val termCache = ConcurrentHashMap<String, DetectedTerm>()
    private val fullDecodeCache = ConcurrentHashMap<String, DecodeResult>()

    var cacheHits: Long = 0
        private set
    var cacheMisses: Long = 0
        private set

    fun getTerm(normalizedTerm: String, sentenceContext: String): DetectedTerm? {
        val key = buildKey(normalizedTerm, sentenceContext)
        val cached = termCache[key]
        if (cached != null) {
            cacheHits++
            return cached.copy(source = "cache")
        }
        cacheMisses++
        return null
    }

    fun putTerm(normalizedTerm: String, sentenceContext: String, result: DetectedTerm) {
        if (termCache.size >= MAX_ENTRIES) {
            // Trim half the cache if it grows too large
            val iterator = termCache.keys().asIterator()
            var count = 0
            while (iterator.hasNext() && count < MAX_ENTRIES / 2) {
                iterator.next()
                iterator.remove()
                count++
            }
        }
        val key = buildKey(normalizedTerm, sentenceContext)
        termCache[key] = result
    }

    fun getDecodeResult(text: String): DecodeResult? {
        val key = text.trim().lowercase()
        val cached = fullDecodeCache[key]
        if (cached != null) {
            cacheHits++
            return cached.copy(processingSource = "cache")
        }
        cacheMisses++
        return null
    }

    fun putDecodeResult(text: String, result: DecodeResult) {
        if (fullDecodeCache.size >= MAX_ENTRIES) {
            val iterator = fullDecodeCache.keys().asIterator()
            var count = 0
            while (iterator.hasNext() && count < MAX_ENTRIES / 2) {
                iterator.next()
                iterator.remove()
                count++
            }
        }
        val key = text.trim().lowercase()
        fullDecodeCache[key] = result
    }

    fun clear() {
        termCache.clear()
        fullDecodeCache.clear()
        cacheHits = 0
        cacheMisses = 0
    }

    fun getStats(): String {
        val total = cacheHits + cacheMisses
        val hitRate = if (total > 0) (cacheHits * 100 / total) else 0
        return "Cached items: ${termCache.size + fullDecodeCache.size} | Hits: $cacheHits | Hit rate: $hitRate%"
    }

    private fun buildKey(term: String, sentence: String): String {
        return "${term.trim().lowercase()}::${sentence.trim().lowercase()}"
    }
}
