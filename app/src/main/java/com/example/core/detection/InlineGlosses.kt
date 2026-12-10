package com.example.core.detection

/**
 * Short phrases that can stand in for an expression *inside* a plain-English sentence
 * ("ngl" → "honestly"). Only for expressions whose meaning doesn't depend on context.
 * Context-dependent words (cooked, ate, tea, fire, ...) get their gloss from ContextResolver
 * instead, so "cooked" is never blindly turned into "performed well".
 */
object InlineGlosses {
    private val GLOSSES = mapOf(
        "ngl" to "honestly",
        "fr" to "for real",
        "frfr" to "for real, seriously",
        "idk" to "I don't know",
        "tbh" to "to be honest",
        "lmao" to "haha",
        "lol" to "haha",
        "lmfao" to "haha",
        "imo" to "in my opinion",
        "imho" to "in my opinion",
        "brb" to "I'll be right back",
        "rn" to "right now",
        "btw" to "by the way",
        "istg" to "I swear",
        "smh" to "(shaking my head)",
        "icymi" to "in case you missed it",
        "ong" to "I swear",
        "wdym" to "what do you mean",
        "ikr" to "I know, right",
        "nvm" to "never mind",
        "lmk" to "let me know",
        "hmu" to "contact me",
        "idc" to "I don't care",
        "ily" to "I love you",
        "imy" to "I miss you",
        "irl" to "in real life",
        "fyi" to "for your information",
        "tmi" to "too much information",
        "asap" to "as soon as possible",
        "np" to "no problem",
        "ty" to "thank you",
        "thx" to "thanks",
        "yw" to "you're welcome",
        "hbu" to "how about you",
        "wbu" to "what about you",
        "wtv" to "whatever",
        "deadass" to "seriously",
        "no cap" to "no lie, seriously",
        "slay" to "did fantastic",
        "rizz" to "charm",
        "sus" to "suspicious",
        "delulu" to "delusional",
        "lowkey" to "kind of",
        "highkey" to "really",
        "touch grass" to "go outside and get some fresh air",
        "left on read" to "ignored the message",
        "caught in 4k" to "caught red-handed",
        "left no crumbs" to "did it perfectly",
        "ate and left no crumbs" to "did an amazing job, perfectly",
        "let him cook" to "let him do his thing",
        "bussin" to "really good",
        "goated" to "the best",
        "finna" to "going to",
        "say less" to "got it, no need to explain",
        "hits different" to "feels especially good",
        "rent free" to "constantly on my mind",
        "main character" to "the center of attention",
        "down bad" to "desperate",
        "spill the tea" to "share the gossip",
        "bet" to "okay, deal",
        "sheesh" to "wow"
    )

    fun forTerm(normalizedTerm: String): String? = GLOSSES[normalizedTerm]
}
