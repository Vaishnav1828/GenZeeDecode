package com.example.core.preprocessing

import com.example.core.model.ContextClassification

/** One contextual reading of an emoji inside a sentence. */
data class EmojiReading(
    val classification: ContextClassification,
    val meaning: String,
    /** Short tone note that can be put in brackets inside a plain-English sentence. */
    val gloss: String,
    val confidence: Int
)

object EmojiProcessor {
    // Regex matching emoji characters, sequences, variation selectors, skin tone modifiers
    private val EMOJI_REGEX = Regex(
        "[\\p{So}\\p{Cn}]|[\uD83C-􏰀-\uDFFF]+|[☀-➿]"
    )

    fun containsEmoji(text: String): Boolean {
        return EMOJI_REGEX.containsMatchIn(text)
    }

    fun extractEmojis(text: String): List<String> {
        return EMOJI_REGEX.findAll(text).map { it.value }.toList()
    }

    fun isSingleEmoji(text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        val emojis = extractEmojis(trimmed)
        return emojis.size == 1 && emojis.first() == trimmed
    }

    // ---------------------------------------------------------------------------------------------
    // Contextual interpretation: the same emoji means different things in different sentences.
    // ---------------------------------------------------------------------------------------------

    private val LAUGH = setOf("lol", "lmao", "lmfao", "haha", "hahaha", "funny", "hilarious", "joke", "jokes", "😂", "🤣", "dead", "dying", "meme", "lmaoo", "ded")
    private val SHOCK = setOf("what", "why", "how", "nah", "wtf", "omg", "seriously", "really", "cringe", "no", "way", "huh", "bruh", "wait")
    private val PRAISE = setOf("cooked", "ate", "fire", "slay", "slayed", "goated", "insane", "crazy", "clean", "smooth", "clutch", "aura", "unreal", "sick", "w")
    private val STRESS = setOf(
        "exam", "exams", "test", "tests", "destroyed", "tired", "sad", "miss", "missed", "hurt", "broke", "failed", "fail",
        "deadline", "work", "homework", "help", "assignment", "boss", "monday", "cooked", "stressed", "exhausted", "pain",
        "finals", "results", "grades", "rent", "broke", "sleep", "crying", "cry", "lost", "hate", "ugh", "kill", "killed"
    )
    private val CUTE = setOf("cute", "adorable", "beautiful", "love", "proud", "wholesome", "sweet", "precious", "baby", "puppy", "kitten", "gorgeous", "pretty", "so good")
    private val DEATH = setOf("died", "funeral", "rip", "passed", "skeleton", "halloween", "poison", "pirate", "bones", "skull", "grave", "cemetery")
    private val REAL_FIRE = setOf("burning", "burnt", "burned", "smoke", "camp", "campfire", "fireplace", "flames", "lit", "candle", "bonfire", "stove", "hot")
    private val COLD = setOf("cold", "freezing", "frozen", "winter", "snow", "ac", "temperature", "degrees", "chilly", "shivering", "ice", "weather")
    private val SELF = setOf("i", "i'm", "im", "me", "my", "myself")

    /**
     * Returns the likely meaning of [emoji] given the rest of the sentence, or null if this emoji has
     * no special contextual handling (the caller then uses the dictionary meaning).
     */
    fun interpret(emoji: String, sentenceLower: String): EmojiReading? {
        val words = Tokenizer.tokenize(sentenceLower).map { it.normalizedText }.filter { it != emoji }.toSet()
        fun any(set: Set<String>) = words.any { it in set }

        return when (emoji) {
            "💀" -> when {
                any(DEATH) && !any(LAUGH) -> EmojiReading(ContextClassification.AMBIGUOUS, "Could be literal (death, skulls) or the usual \"I'm dead\" laughter", "(skull)", 55)
                any(LAUGH) -> EmojiReading(ContextClassification.SLANG, "Dying of laughter: this is extremely funny", "(this is hilarious)", 90)
                any(PRAISE) -> EmojiReading(ContextClassification.SLANG, "Disbelief at how good or wild it was (not literal death)", "(this is unreal)", 85)
                any(SHOCK) -> EmojiReading(ContextClassification.SLANG, "Shock, disbelief or cringe", "(I can't believe this)", 82)
                else -> EmojiReading(ContextClassification.SLANG, "\"I'm dead\": laughing hard or in disbelief (not literal death)", "(laughing / can't believe it)", 78)
            }
            "😭" -> when {
                any(LAUGH) -> EmojiReading(ContextClassification.SLANG, "Crying with laughter", "(laughing so hard)", 88)
                any(CUTE) -> EmojiReading(ContextClassification.SLANG, "Overwhelmed with emotion in a good way (it's too cute / too good)", "(so touched)", 85)
                any(STRESS) -> EmojiReading(ContextClassification.SLANG, "Exaggerated despair: it was really tough, said dramatically", "(dramatically upset)", 85)
                any(PRAISE) -> EmojiReading(ContextClassification.SLANG, "Overwhelmed by how good it was", "(this is too good)", 80)
                else -> EmojiReading(ContextClassification.SLANG, "Crying, laughing or exaggerated emotion, depending on tone", "(very emotional)", 70)
            }
            "🔥" -> when {
                any(REAL_FIRE) && !any(PRAISE) -> EmojiReading(ContextClassification.LITERAL, "Actual fire or heat", "(fire)", 75)
                else -> EmojiReading(ContextClassification.SLANG, "Impressive, exciting or excellent", "(this is great)", 90)
            }
            "🧢" -> EmojiReading(ContextClassification.SLANG, "That's a lie (cap)", "(that's a lie)", 92)
            "🤡" -> when {
                any(SELF) -> EmojiReading(ContextClassification.SLANG, "Feeling foolish or embarrassed about yourself", "(I feel like a fool)", 85)
                else -> EmojiReading(ContextClassification.SLANG, "Calling someone's behaviour foolish", "(that's clownish)", 82)
            }
            "🗿" -> EmojiReading(ContextClassification.SLANG, "Deadpan, unimpressed or stone-faced reaction", "(deadpan)", 88)
            "🥶" -> when {
                any(COLD) -> EmojiReading(ContextClassification.LITERAL, "Feeling cold", "(freezing)", 85)
                else -> EmojiReading(ContextClassification.SLANG, "Ice cold: impressive, ruthless or cool", "(that's ice cold)", 82)
            }
            else -> null
        }
    }
}
