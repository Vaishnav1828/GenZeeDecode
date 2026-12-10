package com.example.core.detection

import java.util.concurrent.atomic.AtomicReference

/**
 * Everyday English vocabulary, used only to decide whether an unrecognised word is worth treating
 * as a possible *new* slang expression. Without it, every ordinary word the dictionary doesn't
 * know ("match", "dinner") would look "unknown" and trigger an AI request.
 *
 * The full list (~8,000 words) ships as `assets/common_words_en.txt` and is loaded once via [load].
 * A small built-in list keeps things sensible before loading or in unit tests.
 */
object CommonWords {

    private val BUILT_IN = setOf(
        "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "with", "of", "from", "by", "up",
        "he", "she", "it", "they", "we", "you", "i", "me", "him", "her", "them", "us", "is", "am", "are", "was",
        "were", "be", "been", "being", "have", "has", "had", "do", "does", "did", "why", "how", "what", "when",
        "where", "who", "whom", "that", "this", "these", "those", "my", "your", "his", "their", "our", "just",
        "so", "very", "too", "not", "no", "yes", "yeah", "ok", "okay", "u", "ur", "im", "i'm", "it's", "its",
        "don't", "dont", "can't", "cant", "won't", "wont", "that's", "thats", "what's", "whats", "really",
        "about", "after", "again", "all", "also", "back", "because", "before", "could", "day", "even", "every",
        "get", "go", "going", "gonna", "good", "got", "great", "here", "if", "into", "know", "like", "make",
        "man", "more", "much", "need", "new", "now", "one", "only", "out", "over", "people", "say", "see",
        "some", "still", "take", "than", "then", "there", "think", "time", "today", "tomorrow", "want",
        "wanna", "way", "well", "will", "would", "yesterday", "dinner", "lunch", "breakfast", "match", "game",
        "exam", "test", "song", "work", "school", "home", "friend", "friends", "love", "happy", "sad"
    )

    private val loaded = AtomicReference<Set<String>>(emptySet())

    /** Loads the word list (one word per line). Safe to call more than once. */
    fun load(lines: Sequence<String>) {
        val words = lines.map { it.trim().lowercase() }.filter { it.isNotEmpty() && !it.startsWith("#") }.toHashSet()
        if (words.isNotEmpty()) loaded.set(words)
    }

    val isLoaded: Boolean get() = loaded.get().isNotEmpty()

    fun isCommon(word: String): Boolean {
        val w = word.lowercase()
        if (w in BUILT_IN || w in loaded.get()) return true
        // Very small stemmer so "matches", "played", "cooking" count as known.
        for (base in candidateStems(w)) {
            if (base in BUILT_IN || base in loaded.get()) return true
        }
        return false
    }

    private fun candidateStems(w: String): List<String> {
        val out = mutableListOf<String>()
        if (w.endsWith("'s")) out.add(w.dropLast(2))
        if (w.endsWith("ies") && w.length > 4) out.add(w.dropLast(3) + "y")
        if (w.endsWith("es") && w.length > 3) out.add(w.dropLast(2))
        if (w.endsWith("s") && w.length > 3) out.add(w.dropLast(1))
        if (w.endsWith("ed") && w.length > 4) { out.add(w.dropLast(2)); out.add(w.dropLast(1)) }
        if (w.endsWith("ing") && w.length > 5) { out.add(w.dropLast(3)); out.add(w.dropLast(3) + "e") }
        if (w.endsWith("ly") && w.length > 4) out.add(w.dropLast(2))
        if (w.endsWith("er") && w.length > 4) out.add(w.dropLast(2))
        if (w.endsWith("est") && w.length > 5) out.add(w.dropLast(3))
        return out
    }
}
