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

    // Matches, in order: emoji, words (with an inner apostrophe like don't), punctuation clusters.
    // Compiled once: this runs on every debounced keystroke.
    private val tokenRegex = Regex(
        "([\\p{So}\\p{Cn}]|[\uD83C-\uDBFF\uDC00-\uDFFF]+|[\u2600-\u27BF])|([a-zA-Z0-9]+(?:'[a-zA-Z0-9]+)?)|([^\\s\\w]+)"
    )

    private val SENTENCE_END = Regex("[.!?\\n]+")

    /** Curly apostrophes from phone keyboards are normalised (same length, so offsets stay valid). */
    fun normalizeApostrophes(text: String): String = text.replace('\u2019', '\'').replace('\u2018', '\'')

    /**
     * Splits text into sentences and returns each with its start offset in [text].
     * Context rules look at one sentence at a time so that cues don't leak between sentences.
     */
    fun splitSentences(text: String): List<Pair<Int, String>> {
        val result = mutableListOf<Pair<Int, String>>()
        var start = 0
        for (m in SENTENCE_END.findAll(text)) {
            val end = m.range.last + 1
            if (text.substring(start, end).isNotBlank()) result.add(start to text.substring(start, end))
            start = end
        }
        if (start < text.length && text.substring(start).isNotBlank()) result.add(start to text.substring(start))
        return result
    }

    /**
     * Splits text into meaningful tokens including emojis and words,
     * maintaining token positions and normalization.
     */
    fun tokenize(text: String): List<TextToken> {
        if (text.isBlank()) return emptyList()

        val tokens = mutableListOf<TextToken>()
        val source = normalizeApostrophes(text)

        val matches = tokenRegex.findAll(source)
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
    fun extractPhrasesAndTokens(
        text: String,
        customPhrases: List<String> = emptyList(),
        includeBuiltInPhrases: Boolean = true
    ): List<TextToken> {
        // Longest phrases first so "ate and left no crumbs" wins over "left no crumbs".
        val builtIn = if (includeBuiltInPhrases) KNOWN_MULTI_WORD_PHRASES else emptyList()
        val phrases = (builtIn + customPhrases)
            .map { normalizeApostrophes(it.lowercase().trim()) }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedByDescending { it.length }
        val resultTokens = mutableListOf<TextToken>()
        val matchedRanges = mutableListOf<IntRange>()

        val lowerText = normalizeApostrophes(text).lowercase()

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
