package com.example.core.preprocessing

object EmojiProcessor {
    // Regex matching emoji characters, sequences, variation selectors, skin tone modifiers
    private val EMOJI_REGEX = Regex(
        "[\\p{So}\\p{Cn}]|[\uD83C-\uDBFF\uDC00-\uDFFF]+|[\u2600-\u27BF]"
    )

    fun containsEmoji(text: String): Boolean {
        return EMOJI_REGEX.containsMatchIn(text)
    }

    fun extractEmojis(text: String): List<String> {
        return EMOJI_REGEX.findAll(text).map { it.value }.toList()
    }

    fun isSingleEmoji(text: String): Boolean {
        val trimmed = text.trim()
        val emojis = extractEmojis(trimmed)
        return emojis.size == 1 && emojis.first() == trimmed
    }
}
