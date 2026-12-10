package com.example.core.preprocessing

object TextNormalizer {

    private val PUNCTUATION_STRIP_REGEX = Regex("^[\\p{Punct}\\s]+|[\\p{Punct}\\s]+$")
    private val REPEATED_CHARS_REGEX = Regex("([a-zA-Z])\\1{2,}")

    /**
     * Normalizes a raw word or token for matching against slang database:
     * - Lowercases
     * - Strips leading/trailing punctuation and whitespace
     * - Normalizes elongated repeated letters (e.g. "lmaooo" -> "lmao", "frrrr" -> "fr")
     */
    fun normalizeToken(token: String): String {
        val trimmed = token.trim()
        if (trimmed.isEmpty()) return ""

        // If it's an emoji, return as-is
        if (EmojiProcessor.isSingleEmoji(trimmed)) {
            return trimmed
        }

        // Strip surrounding punctuation
        val stripped = trimmed.replace(PUNCTUATION_STRIP_REGEX, "").lowercase()

        // Handle elongated character repetitions (e.g. frrrr -> fr, lmaooo -> lmao)
        // If word is not in common dictionary with repeats, reduce 3+ repeats to 1 or 2
        val deduplicated = normalizeRepeatedCharacters(stripped)

        return deduplicated
    }

    /**
     * Normalizes a full sentence or paragraph for general comparison while preserving words.
     */
    fun normalizeSentence(text: String): String {
        return text.trim()
            .replace(Regex("\\s+"), " ")
            .lowercase()
    }

    /**
     * Reduces sequences of 3+ identical consecutive letters to 1 or 2.
     * e.g., "soooo" -> "so", "frrrr" -> "fr", "lmaooo" -> "lmao"
     */
    fun normalizeRepeatedCharacters(word: String): String {
        if (word.length <= 2) return word
        // Replace 3 or more repeated letters with a single letter
        val singleReduced = REPEATED_CHARS_REGEX.replace(word) { matchResult ->
            matchResult.groupValues[1]
        }
        return singleReduced
    }

    /**
     * Cleans trailing punctuation from a token while returning the clean string.
     */
    fun cleanPunctuation(token: String): String {
        return token.replace(PUNCTUATION_STRIP_REGEX, "")
    }
}
