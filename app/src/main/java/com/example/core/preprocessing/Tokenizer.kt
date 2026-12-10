package com.example.core.preprocessing

data class TextToken(
    val rawText: String,
    val normalizedText: String,
    val startIndex: Int,
    val endIndex: Int,
    val isEmoji: Boolean = false
)

object Tokenizer {

    // Common multi-word Gen-Z phrases to detect before single-word tokenization
    val KNOWN_MULTI_WORD_PHRASES = listOf(
        "no cap",
        "touch grass",
        "left on read",
        "caught in 4k",
        "rent free",
        "main character",
        "fanum tax",
        "let him cook",
        "ate and left no crumbs"
    )

    /**
     * Splits text into meaningful tokens including emojis and words,
     * maintaining token positions and normalization.
     */
    fun tokenize(text: String): List<TextToken> {
        if (text.isBlank()) return emptyList()

        val tokens = mutableListOf<TextToken>()
        var currentIndex = 0

        // Regex that matches:
        // 1. Emojis
        // 2. Alphanumeric words (including apostrophes/hyphens inside words like don't)
        // 3. Punctuation clusters
        val tokenRegex = Regex(
            "([\\p{So}\\p{Cn}]|[\uD83C-\uDBFF\uDC00-\uDFFF]+|[\u2600-\u27BF])|([a-zA-Z0-9]+(?:'[a-zA-Z0-9]+)?)|([^\\s\\w]+)"
        )

        val matches = tokenRegex.findAll(text)
        for (match in matches) {
            val raw = match.value
            val isEmoji = EmojiProcessor.containsEmoji(raw)
            val normalized = if (isEmoji) raw else TextNormalizer.normalizeToken(raw)

            if (normalized.isNotBlank() || isEmoji) {
                tokens.add(
                    TextToken(
                        rawText = raw,
                        normalizedText = normalized,
                        startIndex = match.range.first,
                        endIndex = match.range.last + 1,
                        isEmoji = isEmoji
                    )
                )
            }
        }

        return tokens
    }

    /**
     * Extracts multi-word phrases and individual tokens from input text.
     */
    fun extractPhrasesAndTokens(text: String, customPhrases: List<String> = emptyList()): List<TextToken> {
        val phrases = (KNOWN_MULTI_WORD_PHRASES + customPhrases).distinct()
        val resultTokens = mutableListOf<TextToken>()
        val matchedRanges = mutableListOf<IntRange>()

        val lowerText = text.lowercase()

        // 1. Detect multi-word phrases first
        for (phrase in phrases) {
            val phraseLower = phrase.lowercase()
            var startSearch = 0
            while (startSearch < lowerText.length) {
                val index = lowerText.indexOf(phraseLower, startSearch)
                if (index == -1) break

                val range = index until (index + phrase.length)
                // Check word boundary
                val isStartBoundary = index == 0 || !lowerText[index - 1].isLetterOrDigit()
                val isEndBoundary = range.last + 1 >= lowerText.length || !lowerText[range.last + 1].isLetterOrDigit()

                // Check overlap
                val overlaps = matchedRanges.any { it.first <= range.last && range.first <= it.last }

                if (isStartBoundary && isEndBoundary && !overlaps) {
                    val rawSubstring = text.substring(range)
                    resultTokens.add(
                        TextToken(
                            rawText = rawSubstring,
                            normalizedText = phraseLower,
                            startIndex = index,
                            endIndex = index + phrase.length,
                            isEmoji = false
                        )
                    )
                    matchedRanges.add(range)
                }
                startSearch = index + phrase.length
            }
        }

        // 2. Tokenize the rest of the text
        val singleTokens = tokenize(text)
        for (token in singleTokens) {
            val tokenRange = token.startIndex until token.endIndex
            val overlaps = matchedRanges.any { it.first <= tokenRange.last && tokenRange.first <= it.last }
            if (!overlaps) {
                resultTokens.add(token)
            }
        }

        return resultTokens.sortedBy { it.startIndex }
    }
}
