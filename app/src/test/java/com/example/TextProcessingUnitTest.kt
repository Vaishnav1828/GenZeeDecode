package com.example

import com.example.core.context.ContextResolver
import com.example.core.model.ContextClassification
import com.example.core.preprocessing.EmojiProcessor
import com.example.core.preprocessing.TextNormalizer
import com.example.core.preprocessing.Tokenizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextProcessingUnitTest {

    @Test
    fun testTextNormalizerRepeatedChars() {
        assertEquals("fr", TextNormalizer.normalizeToken("frrrr"))
        assertEquals("lmao", TextNormalizer.normalizeToken("lmaooo"))
        assertEquals("cooked", TextNormalizer.normalizeToken("cookeddd"))
        assertEquals("ngl", TextNormalizer.normalizeToken("NGL!!!"))
    }

    @Test
    fun testEmojiProcessor() {
        assertTrue(EmojiProcessor.containsEmoji("Bro he cooked 💀"))
        assertTrue(EmojiProcessor.isSingleEmoji("💀"))
        assertFalse(EmojiProcessor.isSingleEmoji("cooked"))
        val emojis = EmojiProcessor.extractEmojis("🔥 that's fire fr 😭")
        assertEquals(listOf("🔥", "😭"), emojis)
    }

    @Test
    fun testTokenizerMultiWordPhrases() {
        val text = "No cap bro he needs to touch grass"
        val tokens = Tokenizer.extractPhrasesAndTokens(text)
        val phrases = tokens.map { it.normalizedText }

        assertTrue(phrases.contains("no cap"))
        assertTrue(phrases.contains("touch grass"))
    }

    @Test
    fun testContextResolverCooked() {
        // Literal usage with food context
        val literalResult = ContextResolver.analyzeContext(
            term = "cooked",
            normalizedTerm = "cooked",
            fullSentence = "I cooked dinner for the family",
            tokenIndex = 1,
            allTokens = listOf("i", "cooked", "dinner", "for", "the", "family"),
            defaultGenZMeaning = "Performed extremely well",
            literalMeaning = "Prepared food with heat"
        )
        assertEquals(ContextClassification.LITERAL, literalResult.classification)
        assertFalse(literalResult.isSlang)

        // Slang usage in gaming / conversational context
        val slangResult = ContextResolver.analyzeContext(
            term = "cooked",
            normalizedTerm = "cooked",
            fullSentence = "Bro cooked in that match fr 💀",
            tokenIndex = 1,
            allTokens = listOf("bro", "cooked", "in", "that", "match", "fr", "💀"),
            defaultGenZMeaning = "Performed extremely well",
            literalMeaning = "Prepared food with heat"
        )
        assertEquals(ContextClassification.SLANG, slangResult.classification)
        assertTrue(slangResult.isSlang)
    }

    @Test
    fun testContextResolverCap() {
        val literalCap = ContextResolver.analyzeContext(
            term = "cap",
            normalizedTerm = "cap",
            fullSentence = "He was wearing a baseball cap",
            tokenIndex = 4,
            allTokens = listOf("he", "was", "wearing", "a", "baseball", "cap"),
            defaultGenZMeaning = "Lie, falsehood",
            literalMeaning = "Head covering"
        )
        assertEquals(ContextClassification.LITERAL, literalCap.classification)

        val slangCap = ContextResolver.analyzeContext(
            term = "cap",
            normalizedTerm = "cap",
            fullSentence = "That's pure cap bro",
            tokenIndex = 2,
            allTokens = listOf("that's", "pure", "cap", "bro"),
            defaultGenZMeaning = "Lie, falsehood",
            literalMeaning = "Head covering"
        )
        assertEquals(ContextClassification.SLANG, slangCap.classification)
    }
}
