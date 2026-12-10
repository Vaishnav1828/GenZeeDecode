package com.example.core.context

import com.example.core.model.ContextClassification
import com.example.core.preprocessing.EmojiProcessor

data class ContextAnalysisResult(
    val classification: ContextClassification,
    /** 0-100. Below [ContextResolver.CONFIDENT_THRESHOLD] the result is treated as uncertain. */
    val confidence: Int,
    val contextualMeaning: String,
    val isSlang: Boolean,
    /** Other plausible readings when the meaning is not settled. */
    val alternativeMeanings: List<String> = emptyList(),
    /** Short phrase that can replace the term inside a plain-English sentence. */
    val inlineGloss: String? = null,
    /** True when the resolver picked a sense from the context (instead of the default dictionary meaning). */
    val senseResolved: Boolean = false
) {
    /** Uncertain results are the only ones that may justify an AI request. */
    val isUncertain: Boolean
        get() = classification == ContextClassification.AMBIGUOUS ||
            confidence < ContextResolver.CONFIDENT_THRESHOLD
}

/**
 * Decides whether an expression is used literally or informally, using the words around it.
 *
 * Every rule scores evidence for each reading (phrase patterns, nearby words, emoji, other slang in
 * the same sentence) and only commits to a reading when one side clearly wins. When the evidence is
 * thin or mixed it returns AMBIGUOUS instead of guessing, so the caller can show the uncertainty or
 * ask Gemini.
 *
 * The resolver works on one sentence at a time: the caller passes the sentence that contains the
 * term, so cues from a different sentence ("I cooked dinner. Bro cooked in that match") don't leak.
 */
object ContextResolver {

    const val CONFIDENT_THRESHOLD = 75

    // ---------------------------------------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------------------------------------

    /**
     * @param fullSentence the sentence (or short message) containing the term
     * @param tokenIndex index of the term inside [allTokens]
     * @param allTokens normalized tokens of [fullSentence] (multi-word phrases count as one token)
     * @param rawToken the term exactly as the user typed it (used for capitalisation cues like "GOAT")
     */
    fun analyzeContext(
        term: String,
        normalizedTerm: String,
        fullSentence: String,
        tokenIndex: Int,
        allTokens: List<String>,
        defaultGenZMeaning: String,
        literalMeaning: String?,
        rawToken: String? = null,
        category: String? = null
    ): ContextAnalysisResult {
        val ctx = Ctx(fullSentence, tokenIndex, allTokens, normalizedTerm)

        if (normalizedTerm in COOKED_FORMS) return resolveCooked(ctx, normalizedTerm, literalMeaning)
        if (normalizedTerm == "ate") return resolveAte(ctx, defaultGenZMeaning, literalMeaning)
        if (category == "emoji" || EmojiProcessor.isSingleEmoji(normalizedTerm)) {
            EmojiProcessor.interpret(normalizedTerm, ctx.lower)?.let { reading ->
                return ContextAnalysisResult(
                    classification = reading.classification,
                    confidence = reading.confidence,
                    contextualMeaning = reading.meaning,
                    isSlang = reading.classification == ContextClassification.SLANG,
                    inlineGloss = reading.gloss,
                    senseResolved = true
                )
            }
        }

        val rule = RULES[normalizedTerm]
        if (rule != null) return applyRule(rule, ctx, defaultGenZMeaning, literalMeaning, rawToken)

        // Abbreviations, emoji and slang-only words have no everyday literal reading.
        return ContextAnalysisResult(
            classification = ContextClassification.SLANG,
            confidence = 95,
            contextualMeaning = defaultGenZMeaning,
            isSlang = true
        )
    }

    /** True if the term has more than one possible reading and needs context to decide. */
    fun isContextDependent(normalizedTerm: String): Boolean =
        normalizedTerm in COOKED_FORMS || normalizedTerm == "ate" || RULES.containsKey(normalizedTerm)

    // ---------------------------------------------------------------------------------------------
    // Context helper
    // ---------------------------------------------------------------------------------------------

    internal class Ctx(
        sentence: String,
        val index: Int,
        val tokens: List<String>,
        val term: String
    ) {
        val lower: String = sentence.lowercase()
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')
            .replace(Regex("\\s+"), " ")
            .trim()

        fun has(regex: Regex): Boolean = regex.containsMatchIn(lower)

        fun before(n: Int): List<String> =
            if (index <= 0) emptyList() else tokens.subList((index - n).coerceAtLeast(0), index)

        fun after(n: Int): List<String> =
            if (index >= tokens.size - 1) emptyList()
            else tokens.subList(index + 1, (index + 1 + n).coerceAtMost(tokens.size))

        fun near(n: Int): List<String> = before(n) + after(n)

        fun countNear(words: Set<String>, n: Int): Int = near(n).count { it in words }

        fun anyAfter(words: Set<String>, n: Int): Boolean = after(n).any { it in words }

        fun anyBefore(words: Set<String>, n: Int): Boolean = before(n).any { it in words }

        fun anywhere(words: Set<String>): Boolean = tokens.any { it in words && it != term }

        /** Other slang, slang emoji or abbreviations in the same sentence. */
        val slangSignals: Int = tokens.withIndex().count { (i, t) -> i != index && t in GENERAL_SLANG_MARKERS }

        /** The term is the whole message ("Bet." / "Cap" / "Sick!"). */
        val isSingleWord: Boolean = tokens.count { !EmojiProcessor.isSingleEmoji(it) } <= 1
    }

    // ---------------------------------------------------------------------------------------------
    // "cooked": three readings (prepared food / did amazingly / in trouble)
    // ---------------------------------------------------------------------------------------------

    private val COOKED_FORMS = setOf("cooked", "i'm cooked", "we are cooked")

    private fun resolveCooked(ctx: Ctx, normalizedTerm: String, literalMeaning: String?): ContextAnalysisResult {
        var literal = 0
        var performed = 0
        var trouble = 0

        if (normalizedTerm == "i'm cooked" || normalizedTerm == "we are cooked") trouble += 3

        // Literal: food or cooking words around it.
        val foodAfter = ctx.anyAfter(FOOD, 4)
        if (foodAfter) literal += 3
        if (ctx.anyBefore(FOOD, 4)) literal += 2
        if (ctx.anywhere(KITCHEN)) literal += 1
        if (ctx.has(Regex("\\b(well|fully|half|perfectly|properly|freshly|home|slow|over|under|evenly)[ -]?cooked\\b"))) literal += 3
        if (ctx.has(Regex("\\bcooked (for|with) (me|us|my|the|everyone|family|him|her|them|our|his|their|you|u|guests|friends)\\b"))) literal += 2
        if (ctx.has(Regex("\\bcooked (some|something|a|an|up a|up some|it all|everything)\\b"))) literal += 1

        // Performed amazingly.
        if (ctx.has(Regex("\\bcooked (in|on|during) (that|the|this|today's|tonight's|his|her|their|my) (match|game|round|final|finals|set|exam|test|interview|presentation|debate|fight|race|show|performance|track|song|verse|battle|tournament|game's)"))) performed += 4
        if (ctx.has(Regex("\\bcooked (him|her|them|everyone|everybody|the other team|the opponents?|the competition|the whole|that team|the lobby|that guy)\\b"))) performed += 3
        if (!foodAfter && ctx.has(Regex("\\b(bro|he|she|they|blud|dude|man|you|u|bestie|sis|this guy|that guy|my boy|my guy|they really|he really|she really|bro really)( really| totally| absolutely| lowkey| straight up| actually| literally)? cooked\\b"))) performed += 2
        if (!foodAfter && ctx.countNear(PERFORMANCE, 5) > 0) performed += 2
        if (ctx.near(3).any { it in setOf("🔥", "🐐", "💯", "goated", "fire", "insane", "crazy") }) performed += 1

        // In trouble / exhausted / overwhelmed.
        if (ctx.has(Regex("\\b(i'm|im|i am|we're|we are|you're|youre|you are|ur|u r|he's|hes|she's|shes|they're|theyre|we so|i'm so)( so| totally| absolutely| lowkey| actually| literally| genuinely| fully| officially| completely)? (so )?cooked\\b")) &&
            !ctx.has(Regex("\\b(we|i|you) (really |totally |absolutely |lowkey |actually |literally )?cooked (in|on|him|her|them|everyone)\\b"))
        ) trouble += 3
        if (ctx.has(Regex("\\b(got|get|getting|gets|been) (so |absolutely |completely )?cooked\\b"))) trouble += 3
        val hardSituation = ctx.anywhere(HARD_SITUATION)
        if (hardSituation && trouble > 0) trouble += 1

        // A bare "I cooked" / "we cooked" with nothing else is the plain past tense.
        if (ctx.has(Regex("\\b(i|we) cooked\\b")) && performed == 0 && trouble == 0) literal += 1

        val generalSlang = if (ctx.slangSignals > 0) 1 else 0
        val bestSlang = maxOf(performed, trouble) + generalSlang

        val performedMeaning = "Did amazingly well / totally dominated"
        val troubleMeaning = "Exhausted, overwhelmed or in serious trouble"
        val literalText = literalMeaning ?: "Prepared food with heat"

        return when {
            literal >= 2 && literal - bestSlang >= 2 -> ContextAnalysisResult(
                classification = ContextClassification.LITERAL,
                confidence = confidenceFor(literal - bestSlang),
                contextualMeaning = literalText,
                isSlang = false,
                senseResolved = true
            )
            trouble > performed && trouble + generalSlang - literal >= 2 -> {
                if (hardSituation || normalizedTerm == "we are cooked" || ctx.has(Regex("\\bwe('re| are|re)( so)? cooked\\b"))) {
                    ContextAnalysisResult(
                        classification = ContextClassification.SLANG,
                        confidence = if (hardSituation) 82 else 78,
                        contextualMeaning = if (hardSituation)
                            "Overwhelmed or in trouble because of what happened (e.g. it went badly)"
                        else "In serious trouble / doomed",
                        isSlang = true,
                        alternativeMeanings = listOf("Completely exhausted", "Doomed, no way to recover"),
                        inlineGloss = if (hardSituation) "completely overwhelmed (it went badly)" else "in serious trouble",
                        senseResolved = true
                    )
                } else {
                    // "I'm cooked." on its own: clearly slang, but which slang sense is unclear.
                    ContextAnalysisResult(
                        classification = ContextClassification.AMBIGUOUS,
                        confidence = 60,
                        contextualMeaning = "Informal: either exhausted, overwhelmed, or in serious trouble. The message doesn't say which.",
                        isSlang = true,
                        alternativeMeanings = listOf("Exhausted / worn out", "In serious trouble / doomed", "Overwhelmed"),
                        inlineGloss = "done for (exhausted or in trouble)",
                        senseResolved = true
                    )
                }
            }
            performed >= trouble && performed + generalSlang - literal >= 2 -> ContextAnalysisResult(
                classification = ContextClassification.SLANG,
                confidence = confidenceFor(performed + generalSlang - literal),
                contextualMeaning = performedMeaning,
                isSlang = true,
                alternativeMeanings = listOf("In trouble (as in \"we're cooked\")"),
                inlineGloss = "did amazingly",
                senseResolved = true
            )
            else -> ContextAnalysisResult(
                classification = ContextClassification.AMBIGUOUS,
                confidence = 50,
                contextualMeaning = "Could mean prepared food, did amazingly, or is in trouble. Not enough context.",
                isSlang = false,
                alternativeMeanings = listOf(literalText, performedMeaning, troubleMeaning),
                senseResolved = true
            )
        }
    }

    // ---------------------------------------------------------------------------------------------
    // "ate": consumed food vs did an amazing job
    // ---------------------------------------------------------------------------------------------

    private fun resolveAte(ctx: Ctx, slangMeaning: String, literalMeaning: String?): ContextAnalysisResult {
        var literal = 0
        var slang = 0

        val foodAfter = ctx.anyAfter(FOOD, 4)
        if (foodAfter) literal += 3
        if (ctx.has(Regex("\\bate (some|something|everything|nothing|too much|a lot|so much|already|out|together|with|before|after|at|there|here|alone|lunch|dinner|breakfast|earlier|late|last night|yesterday|today)\\b"))) literal += 2
        if (ctx.anywhere(setOf("hungry", "restaurant", "full", "delicious", "tasty", "yummy", "cafeteria", "canteen", "starving", "stomach", "fed"))) literal += 1
        if (ctx.has(Regex("\\b(dog|dogs|cat|cats|baby|kid|kids|cow|cows|bird|birds|horse|goat|goats|sheep|rabbit|mouse|rat|rats|monkey|fish|deer) ate\\b"))) literal += 2

        if (!foodAfter && ctx.has(Regex("\\bate (that|this|it up|down|so hard|fr|frfr|no crumbs|that up|everyone up|them up|it fr)\\b"))) slang += 2
        if (ctx.has(Regex("\\b(left no crumbs|ate and left|no crumbs)\\b"))) slang += 3
        if (ctx.has(Regex("\\b(really|absolutely|totally|literally|lowkey|straight up|so|actually|completely) ate\\b")) && !foodAfter) slang += 2
        if (ctx.has(Regex("\\b(she|he|they|bro|sis|girl|queen|king|you|u|bestie|mother|mama)( really| absolutely| totally| literally| lowkey| straight up| so| actually)? ate\\b")) && !foodAfter) slang += 1
        if (ctx.countNear(PERFORMANCE, 4) > 0) slang += 2
        if (ctx.after(1).isEmpty() && ctx.before(1).isNotEmpty() && !foodAfter) slang += 1
        if (ctx.near(4).any { it in setOf("💅", "🔥", "✨", "💀", "😭", "slay", "slayed", "mother", "iconic") }) slang += 1
        if (ctx.slangSignals > 0) slang += 1

        return decide(
            literal = literal,
            slang = slang,
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = literalMeaning ?: "Consumed food",
            slangMeaning = "Did an outstanding, flawless job",
            slangGloss = "did an amazing job",
            ambiguousMeaning = "Could mean literally ate food, or (slang) did an amazing job",
            defaultSlangMeaning = slangMeaning
        )
    }

    // ---------------------------------------------------------------------------------------------
    // Generic scored rules for ordinary English words that double as slang
    // ---------------------------------------------------------------------------------------------

    private class Rule(
        val literalPatterns: List<Pair<Regex, Int>> = emptyList(),
        val slangPatterns: List<Pair<Regex, Int>> = emptyList(),
        val literalNear: Set<String> = emptySet(),
        val slangNear: Set<String> = emptySet(),
        val window: Int = 4,
        /** What to answer when there is no evidence either way. */
        val noCue: ContextClassification,
        val literalMeaning: String? = null,
        val slangMeaning: String? = null,
        val slangGloss: String? = null,
        /** Single-word replies like "Bet." or "Cap" are slang. */
        val singleWordIsSlang: Boolean = true,
        /** All-caps spelling ("GOAT", "OP") points to the slang/abbreviation reading. */
        val upperCaseIsSlang: Boolean = false
    )

    private fun applyRule(
        rule: Rule,
        ctx: Ctx,
        defaultGenZMeaning: String,
        literalMeaning: String?,
        rawToken: String?
    ): ContextAnalysisResult {
        var literal = rule.literalPatterns.sumOf { (re, w) -> if (ctx.has(re)) w else 0 }
        var slang = rule.slangPatterns.sumOf { (re, w) -> if (ctx.has(re)) w else 0 }
        literal += ctx.countNear(rule.literalNear, rule.window).coerceAtMost(2) * 2
        slang += ctx.countNear(rule.slangNear, rule.window).coerceAtMost(2)
        if (ctx.slangSignals > 0) slang += 1
        if (rule.singleWordIsSlang && ctx.isSingleWord) slang += 3
        if (rule.upperCaseIsSlang && rawToken != null && rawToken.length >= 2 &&
            rawToken.any { it.isLetter() } && rawToken == rawToken.uppercase()
        ) slang += 3

        return decide(
            literal = literal,
            slang = slang,
            noCue = rule.noCue,
            literalMeaning = rule.literalMeaning ?: literalMeaning ?: "Its ordinary meaning",
            slangMeaning = rule.slangMeaning ?: defaultGenZMeaning,
            slangGloss = rule.slangGloss,
            ambiguousMeaning = null,
            defaultSlangMeaning = defaultGenZMeaning
        )
    }

    private fun decide(
        literal: Int,
        slang: Int,
        noCue: ContextClassification,
        literalMeaning: String,
        slangMeaning: String,
        slangGloss: String?,
        ambiguousMeaning: String?,
        defaultSlangMeaning: String
    ): ContextAnalysisResult {
        val diff = slang - literal
        val ambiguous = ContextAnalysisResult(
            classification = ContextClassification.AMBIGUOUS,
            confidence = 55,
            contextualMeaning = ambiguousMeaning
                ?: "Could be the everyday meaning (${literalMeaning.lowercaseFirst()}) or slang (${slangMeaning.lowercaseFirst()})",
            isSlang = false,
            alternativeMeanings = listOf(literalMeaning, slangMeaning),
            senseResolved = true
        )
        val slangResult = { conf: Int ->
            ContextAnalysisResult(
                classification = ContextClassification.SLANG,
                confidence = conf,
                contextualMeaning = slangMeaning,
                isSlang = true,
                alternativeMeanings = listOf(literalMeaning),
                inlineGloss = slangGloss,
                senseResolved = true
            )
        }
        val literalResult = { conf: Int ->
            ContextAnalysisResult(
                classification = ContextClassification.LITERAL,
                confidence = conf,
                contextualMeaning = literalMeaning,
                isSlang = false,
                senseResolved = true
            )
        }

        return when {
            literal == 0 && slang == 0 -> when (noCue) {
                ContextClassification.LITERAL -> literalResult(65)
                ContextClassification.SLANG -> slangResult(72).copy(contextualMeaning = defaultSlangMeaning.ifBlank { slangMeaning })
                ContextClassification.AMBIGUOUS -> ambiguous
            }
            diff >= 2 -> slangResult(confidenceFor(diff))
            diff <= -2 -> literalResult(confidenceFor(-diff))
            diff == 1 && literal == 0 -> slangResult(72)
            diff == -1 && slang == 0 -> literalResult(72)
            else -> ambiguous
        }
    }

    private fun confidenceFor(margin: Int): Int = (60 + 8 * margin).coerceIn(60, 95)

    private fun String.lowercaseFirst(): String = replaceFirstChar { it.lowercase() }

    private fun re(pattern: String) = Regex(pattern)

    // ---------------------------------------------------------------------------------------------
    // Word lists
    // ---------------------------------------------------------------------------------------------

    internal val FOOD = setOf(
        "dinner", "lunch", "breakfast", "brunch", "supper", "meal", "meals", "food", "pasta", "chicken",
        "rice", "meat", "soup", "vegetables", "veggies", "curry", "dal", "egg", "eggs", "steak", "potatoes",
        "potato", "fish", "salmon", "noodles", "biryani", "roti", "chapati", "beans", "bacon", "sauce",
        "pizza", "burger", "burgers", "sandwich", "cake", "bread", "salad", "fries", "snack", "snacks",
        "apple", "apples", "banana", "bananas", "fruit", "cookies", "cookie", "dessert", "chocolate", "sushi",
        "tacos", "taco", "paneer", "maggi", "oats", "cereal", "mutton", "beef", "pork", "turkey", "shrimp",
        "prawns", "tofu", "stew", "omelette", "omelet", "pancakes", "popcorn", "chips", "spaghetti",
        "lasagna", "dumplings", "momos", "idli", "dosa", "sabzi", "khichdi", "porridge", "toast",
        "sausage", "sausages", "ham", "lamb", "veg", "vegetable", "dish", "dishes", "feast", "leftovers",
        "ramen", "carrots", "broccoli", "corn", "mushrooms", "lentils", "quinoa", "burrito", "kebab", "wings"
    )

    private val KITCHEN = setOf(
        "stove", "oven", "kitchen", "recipe", "pan", "microwave", "grill", "grilled", "bake", "baked",
        "boiled", "fried", "chef", "cooking", "cook", "spices", "spicy", "delicious", "tasty", "hungry",
        "undercooked", "overcooked", "raw", "seasoned", "flavour", "flavor", "ingredients"
    )

    internal val PERFORMANCE = setOf(
        "match", "game", "games", "round", "final", "finals", "set", "performance", "song", "verse",
        "track", "album", "beat", "interview", "presentation", "debate", "argument", "roast", "outfit",
        "look", "show", "solo", "dance", "routine", "role", "speech", "fight", "race", "tournament",
        "concert", "audition", "pitch", "rap", "freestyle", "stage", "makeup", "fit", "vocals", "goal",
        "season", "lobby", "ranked"
    )

    private val HARD_SITUATION = setOf(
        "exam", "exams", "test", "tests", "deadline", "deadlines", "boss", "mom", "dad", "teacher", "grades",
        "results", "result", "assignment", "homework", "project", "tomorrow", "finals", "midterm", "midterms",
        "quiz", "work", "shift", "semester", "viva", "paper", "interview", "bills", "rent", "tired",
        "exhausted", "sleep", "caught", "late", "failed", "fail", "trouble", "busted"
    )

    internal val GENERAL_SLANG_MARKERS = setOf(
        "bro", "bruh", "fr", "frfr", "ngl", "lowkey", "highkey", "deadass", "ong", "istg", "lmao", "lmfao",
        "lol", "tbh", "fam", "sis", "bestie", "blud", "dawg", "no cap", "bussin", "slay", "goated", "sheesh",
        "💀", "😭", "🔥", "💯", "😂", "🤣", "🗿", "💅", "🧢", "🐐", "✨", "🙏"
    )

    private val MUSIC = setOf("song", "track", "beat", "album", "music", "playlist", "bass", "sound", "chorus", "remix", "verse", "ost", "tune", "mixtape")
    private val SLANG_PRAISE_NEAR = setOf("song", "track", "beat", "album", "fit", "outfit", "movie", "show", "look", "verse", "drip", "pic", "photo", "video", "set", "performance", "food", "game", "trick", "move", "shot", "goal", "edit", "concert", "party", "vibe", "vibes")

    // ---------------------------------------------------------------------------------------------
    // Rule table
    // ---------------------------------------------------------------------------------------------

    private val RULES: Map<String, Rule> = mapOf(
        "tea" to Rule(
            literalPatterns = listOf(
                re("\\bthe tea (is|was|tastes|smells) (hot|cold|ready|good|great|delicious|sweet|strong|nice|warm|bitter|lovely|amazing|perfect)") to 3,
                re("\\b(cup|cups|mug|pot|glass|bag|bags|kettle) of tea\\b") to 3,
                re("\\b(drink|drank|drinking|sip|sipped|brew|brewed|brewing|make|made|making|boil|pour|poured|order|ordered|have|having|had) (some |a |the |my |his |her |our |hot |iced |green |black |masala |milk )?tea\\b") to 3,
                re("\\btea (time|break|bag|bags|pot|cup|leaves|shop|stall|party|kettle|towel|spoon|biscuits?|cake)\\b") to 3,
                re("\\b(hot|iced|green|black|milk|masala|herbal|lemon|ginger|chamomile|mint|bubble|sweet|ice|chai|earl grey|jasmine) tea\\b") to 2
            ),
            slangPatterns = listOf(
                re("\\bspill(s|ed|ing|t)? (the |that |some |all the |ur |your |his |her |their |my )?tea\\b") to 4,
                re("\\b(what's|whats|what is|wats|wat's) the tea\\b") to 4,
                re("\\b(here's|heres|got|any|so much|the|some|hot|juicy) tea (on|about|abt)\\b") to 3,
                re("\\bno tea no shade\\b") to 4,
                re("\\btea\\W*(👀|🐸|☕️?👀|💅|sis|bestie|girl)") to 2
            ),
            literalNear = setOf("drink", "drank", "drinking", "sip", "cup", "mug", "hot", "iced", "green", "milk", "sugar", "kettle", "brew", "pot", "chai", "coffee", "honey", "lemon", "herbal", "biscuits", "warm", "boil", "sweet"),
            slangNear = setOf("gossip", "drama", "sis", "girl", "bestie", "👀", "💅", "🐸", "spill", "juicy", "messy"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "The drink (tea)",
            slangMeaning = "Gossip, drama, or juicy insider information",
            slangGloss = "the gossip",
            singleWordIsSlang = false
        ),
        "cap" to Rule(
            literalPatterns = listOf(
                re("\\b(bottle|pen|lens|baseball|knee|graduation|salary|market|gas|swim|swimming|shower|thinking|ice|polar|toe|red|blue|black|white|green|cotton|wool|school|team|trucker|snapback|flat|petrol|fuel|tank|hub|dunce|price|spending|rate|bag) caps?\\b") to 3,
                re("\\b(a|my|his|her|your|their|our|new|old) cap\\b") to 2,
                re("\\bcap (is|was) (missing|lost|broken|off|on|stuck|loose|tight|blue|red|black|new)\\b") to 3,
                re("\\b(wear|wearing|wore|wears|put on|take off|took off|lost|bought|buy|tighten|unscrew|screw on|remove) (a |the |my |his |her |your |their )?(\\w+ )?cap\\b") to 3,
                re("\\bcap on (his|her|my|the|your|their|it|top)\\b") to 2
            ),
            slangPatterns = listOf(
                re("\\b(that's|thats|that is|this is|it's|its|is|sounds like|all|pure|straight|big|huge|total|such|that|ur|you're|that be|what a) cap\\b") to 3,
                re("\\bcap\\W*(fr|bro|ngl|lol|💀|😭|🧢|tbh|bruh)") to 2,
                re("🧢") to 2
            ),
            literalNear = setOf("hat", "head", "bottle", "pen", "lens", "wearing", "wore", "baseball", "lid", "sun"),
            slangNear = setOf("lie", "lying", "liar", "🧢", "fake"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "A hat, or a lid/top (bottle cap, pen cap)",
            slangMeaning = "A lie, or something untrue",
            slangGloss = "a lie"
        ),
        "capping" to Rule(
            literalPatterns = listOf(re("\\bcapping (the|emissions|costs|prices|fees|spending|rates|bottles|off|at)\\b") to 3),
            slangPatterns = listOf(re("\\b(stop|you're|youre|ur|u|is|was|he's|she's|hes|shes|be|keep|you|they're|theyre|quit|why you|y'all|yall|bro's|not) capping\\b") to 3),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Putting a limit or a lid on something",
            slangMeaning = "Lying",
            slangGloss = "lying"
        ),
        "fire" to Rule(
            literalPatterns = listOf(
                re("\\bon fire\\b.*\\b(building|house|car|forest|kitchen|room|tree|apartment|flat|school|truck|bus|plane|ship|home|factory|warehouse|store|shop|office|hotel|field|bush|roof|engine|bike)\\b") to 4,
                re("\\b(building|house|car|forest|kitchen|room|tree|apartment|flat|school|truck|bus|plane|ship|home|factory|warehouse|store|shop|office|hotel|engine|bike)( is| was| caught| on|'s)? (on )?fire\\b") to 4,
                re("\\b(caught|catch|catching|set|sets|setting|start|started|starting|light|lit|lighting|build|built|building a|put out|putting out|open|opened|opening|cease|ceased|returned) (a |the |on |up a )?fire\\b") to 4,
                re("\\bfires?[ -]?(alarm|alarms|truck|engine|fighter|fighters|department|station|place|extinguisher|drill|exit|brigade|safety|hazard|works|wood|pit|escape|service|services|risk|damage|crew)\\b") to 4,
                re("\\b(forest|wild|camp|bon|house|kitchen|gun|grease|brush|electrical|cross|friendly) ?fires?\\b") to 4,
                re("\\bfire (him|her|them|me|you|someone|somebody|people|staff|employees|the (coach|manager|guy|team|employee))\\b") to 3,
                re("\\b(get|got|getting|be|been) fired\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(is|was|are|were|so|that's|thats|this is|this|it's|its|straight|pure|lowkey|highkey|kinda|actually|literally|absolutely|too|that|looks|sounds|lookin|looking|sounding|be|been|stay|still|lowk|hella|mad|pretty) fire\\b(?! (alarm|alarms|truck|engine|fighter|department|station|place|extinguisher|drill|exit|brigade|hazard|safety|risk))") to 3,
                re("\\bfire\\W*(fr|frfr|bro|ngl|🔥|af|asf|tho|though|ong|💯|no cap)") to 2,
                re("\\bon fire (today|tonight|lately|rn|this (season|game|match|week|year))\\b") to 3
            ),
            literalNear = setOf("smoke", "burning", "flames", "flame", "burn", "burnt", "burned", "firefighters", "911", "emergency", "evacuate", "evacuated", "ash", "blaze", "extinguisher", "alarm"),
            slangNear = SLANG_PRAISE_NEAR + setOf("🔥", "💯"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Actual fire / flames (or firing someone from a job)",
            slangMeaning = "Excellent, amazing or impressive",
            slangGloss = "amazing"
        ),
        "sick" to Rule(
            literalPatterns = listOf(
                re("\\b(i'm|im|i am|i was|i feel|i felt|i got|i've been|ive been|he's|hes|he is|she's|shes|she is|they're|he was|she was|they were|been|getting|got|feeling|feel|feels|felt|fell|falling|call(ed)? in|calling in|stay home|stayed home|my (mom|dad|son|daughter|kid|baby|dog|cat|brother|sister|friend) is)( so| really| very| too| super| kinda| a bit)? sick\\b") to 3,
                re("\\bsick (today|yesterday|at home|in bed|leave|day|days|note|bag|kid|kids|child|patient|patients|people|person|again|all week|since|with|from|tomorrow|this week)\\b") to 3,
                re("\\bsick (to|in) (my|the|his|her) stomach\\b") to 3,
                re("\\bsick (of|and tired)\\b") to 4,
                re("\\b(seasick|carsick|homesick|lovesick|airsick)\\b") to 2
            ),
            slangPatterns = listOf(
                re("\\b(that|this|it|that's|thats|it's|its|how|looks|look|sounds|sound|was|is|so|that was|this is|too|hella|mad|lowkey) (so |really |lowkey |kinda |pretty |hella |mad |super )?sick\\b") to 2,
                re("\\bsick (trick|tricks|move|moves|beat|beats|song|track|goal|shot|play|car|bike|fit|drip|kick|kickflip|flip|combo|jump|dunk|save|view|pic|photo|video|edit|riff|solo|drop|ride|setup|shoes|kicks)\\b") to 3,
                re("\\bsick\\W*(bro|dude|man|bruh|fr|ngl|🔥|🤙|💯)") to 2
            ),
            literalNear = setOf("fever", "cold", "flu", "covid", "doctor", "hospital", "medicine", "meds", "vomit", "vomiting", "throwing", "threw", "stomach", "headache", "cough", "rest", "bed", "ill", "nauseous", "nausea", "pills", "clinic", "school", "work", "office"),
            slangNear = setOf("trick", "move", "beat", "song", "goal", "shot", "fit", "car", "skate", "board", "dunk", "edit", "🔥", "🤙", "dude", "bro"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Ill / unwell",
            slangMeaning = "Extremely cool or impressive",
            slangGloss = "really cool"
        ),
        "mid" to Rule(
            literalPatterns = listOf(
                re("\\bmid[- ]?(day|night|year|week|month|term|terms|semester|season|air|way|range|size|point|afternoon|morning|evening|life|twenties|thirties|forties|20s|30s|40s|50s|60s|january|february|march|april|may|june|july|august|september|october|november|december|sentence|flight|conversation|section|level|lane|laner|field|fielder|wicket|innings|game|match|price|priced|budget|career|journey|way through|century|90s|80s|2000s)\\b") to 3,
                re("\\b(in the|by|around|until|from|since|early to|late|early) mid\\b") to 3,
                re("\\bmid-\\w") to 2
            ),
            slangPatterns = listOf(
                re("\\b(is|was|are|were|so|kinda|lowkey|highkey|pretty|mad|that's|thats|it's|its|honestly|straight|kind of|totally|super|very|just|lowk|hella|bit|lil|be|lookin|looking|sounds|tastes|tasted|looks|been|mid as|real) mid\\b") to 3,
                re("\\bmid\\W*(af|fr|tbh|ngl|ong|asf|bro|lol|💀|😭|🥱|honestly|at best)") to 2
            ),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Middle (e.g. mid-day)",
            slangMeaning = "Average, mediocre or unimpressive",
            slangGloss = "pretty average"
        ),
        "goat" to Rule(
            literalPatterns = listOf(
                re("\\bgoats?\\b.*\\b(farm|milk|cheese|grass|sheep|cow|cows|animal|animals|kid|pen|herd|zoo|eat|ate|eating|graze|grazing|horns|petting|meat|mutton|curry|bleat)\\b") to 3,
                re("\\b(farm|milk|cheese|sheep|cow|cows|animal|animals|pet|baby|mountain|wild|herd of|petting|goat's|billy) goats?\\b") to 3,
                re("\\bgoat (milk|cheese|meat|curry|farm|yoga|pen)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(is|are|you're|youre|ur|u r|he's|she's|hes|shes|was|literally|absolute|certified|da|biggest|the real|true|actual) (the |a |da )?goat\\b") to 3,
                re("🐐") to 3
            ),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "The animal (goat)",
            slangMeaning = "Greatest Of All Time",
            slangGloss = "greatest of all time",
            singleWordIsSlang = true,
            upperCaseIsSlang = true
        ),
        "bet" to Rule(
            literalPatterns = listOf(
                re("\\b(i|you|we|i'll|ill|wanna|want to|place|placed|make|made|won|lost|lose|win|safe|best|good|bad|big|your|a|the|my|wanna make a|side|betting|smart) bet\\b") to 2,
                re("\\bbet (you|u|that|on|money|it|he|she|they|the|this|my|ur|your|\\$|\\d|against|everything|my life)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(ok|okay|k|aight|ight|alright|yeah|yea|yes|yup|cool|say less|sure)\\W+bet\\b") to 3,
                re("^bet\\W+(see you|cya|i'll|ill|we|say less|fr|bro|💯|🤝|let's|lets|sounds|omw|on my way|be there|deal)") to 3,
                re("\\bbet\\W*(💯|🤝|👍|bro|fam|dawg)\\W*$") to 2
            ),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "A wager (betting on something), or \"I'm sure\"",
            slangMeaning = "OK / agreed / deal",
            slangGloss = "okay, deal"
        ),
        "period" to Rule(
            literalPatterns = listOf(
                re("\\b(time|class|first|second|third|fourth|last|next|free|trial|waiting|grace|notice|cooling|probation|probationary|holding|this|that|a|menstrual|lunch|study|reporting|long|short|same|whole|entire|given|specific|certain|transition|billing|warranty|rest|recovery|incubation|historical|victorian|jurassic|sales|payment|exam|tax|honeymoon|any|limited|extended|brief) periods?\\b") to 3,
                re("\\bperiods? (of|pain|pains|cramps|tracker|products|pad|pads|blood|starts|started|ends|ended|is late|was late|between|when|during|came|comes|drama|piece|costume|app)\\b") to 3,
                re("\\b(my|her|on my|on her|got my|got her|missed my|missed her|on their) periods?\\b") to 4
            ),
            slangPatterns = listOf(
                re("\\bperiod\\W*(💅|💯|‼|🙌|👏|sis|bestie|girl|queen|end of discussion|end of story)") to 3,
                re("\\w+ \\w+ \\w+.*\\bperiod\\W*$") to 2
            ),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "A length of time, a class period, or menstruation",
            slangMeaning = "End of discussion (strong emphasis)",
            slangGloss = "and that's final",
            singleWordIsSlang = false
        ),
        "ghost" to Rule(
            literalPatterns = listOf(
                re("\\bghosts? (story|stories|town|ship|hunt|hunting|hunter|hunters|tour|costume|movie|film|pepper|kitchen|writer|image|protocol|light|train|walk|sighting)\\b") to 3,
                re("\\b(a|the|scary|haunted|friendly|real|holy|seen a|saw a|see a|believe in|believe in a) ghosts?\\b") to 2
            ),
            slangPatterns = listOf(
                re("\\bghost (me|him|her|them|you|u|us|my|people|everyone|someone|ppl)\\b") to 3,
                re("\\b(gonna|going to|just|totally|completely|lowkey|don't|dont|didn't|didnt|will|would|why did you|why'd you|you|he|she|they|bro) ghost\\b") to 2
            ),
            literalNear = setOf("haunted", "halloween", "spirit", "spirits", "scary", "horror", "boo", "👻", "paranormal", "spooky"),
            slangNear = setOf("texts", "text", "texting", "messages", "replied", "reply", "date", "dating", "talking", "dms"),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "A spirit / ghost",
            slangMeaning = "To suddenly stop replying and cut off contact",
            slangGloss = "suddenly stop replying to",
            singleWordIsSlang = false
        ),
        "chat" to Rule(
            literalPatterns = listOf(
                re("\\b(group|voice|video|live|team|class|family|private|customer|the|a|our|this|that|quick|little|long|short|good|nice|have a|had a|let's|lets|to|can|we|i|will|wanna|want to|gonna|in the|in|on|on the|ur|your|my|whatsapp|discord|telegram|insta) chats?\\b") to 2,
                re("\\bchats? (with|to|about|later|soon|tomorrow|tonight|app|room|box|history|support|bot|gpt|window|log|logs|group|feature|list)\\b") to 3
            ),
            slangPatterns = listOf(
                re("^chat\\W*(is this|is it|are we|what|did|look|we|i|he|she|they|am i|y'all|yall|who|why|how|lowkey|be honest|real|help)") to 3,
                re("\\bchat,? is this real\\b") to 4
            ),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "A conversation / to talk",
            slangMeaning = "Addressing your friends like a livestream audience",
            slangGloss = "everyone",
            singleWordIsSlang = false
        ),
        "fit" to Rule(
            literalPatterns = listOf(
                re("\\bfit (in|into|on|for|the|well|perfectly|together|through|right|you|me|him|her|them|my|our|in with|inside|under|everything|all|it|this|that|a|an)\\b") to 3,
                re("\\b(doesn't|didn't|don't|won't|will|would|can|can't|cannot|should|might|to|it|they|we|wouldn't|couldn't|could|must|may|does|did|perfect|good|bad|best|tight|loose|slim|regular|relaxed|great|right|keep|stay|get|getting|staying|physically|healthy|fit and) fit\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(fit check|the fit|this fit|that fit|her fit|his fit|my fit|ur fit|your fit|today's fit|todays fit|ootd fit|their fit|whole fit)\\b") to 2,
                re("\\bfit (is|was|goes|go|went|looks|looking|lookin|be|hard|tho|fr|so|too|🔥|clean|crazy|insane|immaculate|hits|ate|slaps|fire|is fire|is so)\\b") to 2
            ),
            literalNear = setOf("gym", "workout", "exercise", "running", "diet", "size", "sizes", "shoes", "lid", "box", "space", "room", "schedule", "criteria", "role", "job"),
            slangNear = setOf("outfit", "drip", "clothes", "wearing", "🔥", "💅", "ootd", "shoes", "jacket", "hoodie", "fire", "clean", "hard"),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "Right size / healthy and in shape",
            slangMeaning = "Outfit",
            slangGloss = "outfit",
            singleWordIsSlang = false
        ),
        "valid" to Rule(
            literalPatterns = listOf(
                re("\\bvalid (point|points|argument|reason|reasons|id|ticket|passport|email|password|license|licence|input|option|answer|concern|concerns|question|excuse|until|for|in|through|date|address|card|document|proof|claim|visa|number|entry|data|offer|criticism|test|method|result|results|statement)\\b") to 3,
                re("\\b(a|is|be|are|not|isn't|still|remain|remains|legally|considered|deemed|becomes|was|were) valid\\b") to 1
            ),
            slangPatterns = listOf(
                re("\\b(so|totally|lowkey|highkey|very|mad|hella|completely|super) valid\\b") to 2,
                re("\\bvalid\\W*(fr|bro|ngl|tbh|💯|af|asf|ong)") to 2
            ),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "Acceptable / legitimate",
            slangMeaning = "Totally fair, understandable or approved",
            slangGloss = "totally fair"
        ),
        "giving" to Rule(
            literalPatterns = listOf(
                re("\\bgiving (a|an|the|me|you|him|her|them|us|it|up|back|out|away|in|birth|blood|money|gifts|advice|feedback|presentation|presentations|talk|speech|lecture|someone|somebody|people|my|his|their|our|your|some|all|everything|this|that|thanks|way|off|tips|orders|evidence|time|instructions|directions|support|food|a hand|notice)\\b") to 4,
                re("\\b(thanks|gift|care|life|forgiving|giving tuesday|giving season)\\b") to 1
            ),
            slangPatterns = listOf(
                re("\\b(it's|its|it is|it was|that's|thats|this is|the fit|fit|outfit|look|lowkey|highkey|very|so|lowk|ts) giving\\b") to 3,
                re("\\bgiving (main character|villain|\\w+ vibes|\\w+ energy|\\w+ era|delulu|rich|old money|clown|pick me|cringe|nothing)\\b") to 2
            ),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "Handing something over",
            slangMeaning = "Has the vibe of / reminds me of",
            slangGloss = "has the vibe of",
            singleWordIsSlang = false
        ),
        "serving" to Rule(
            literalPatterns = listOf(
                re("\\bserving (food|dinner|lunch|breakfast|drinks|coffee|tea|customers|guests|the|a|in|on|as|time|size|suggestion|tray|dish|spoon|bowl|people|up|the community|our|their|his|her|my|your|\\d|tables|soup|pizza|beer|wine|food|everyone|country|nation|army|military|sentence|jail|prison)\\b") to 3,
                re("\\b(per|one|two|a|each|single|first) servings?\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\bserving (looks|face|cunt|body|realness|lewks|fashion|vibes|main character|eleganza|beauty|💅|it|lewk|visuals|bars|confidence|aura)\\b") to 3,
                re("\\b(she's|shes|he's|hes|they're|ur|you're|youre|always|really|literally|absolutely|lowkey|be|been|stay|just|she|he|they|you) serving\\W*($|💅|✨|🔥)") to 3
            ),
            literalNear = setOf("restaurant", "waiter", "waitress", "menu", "customers", "cafe", "tray", "plate", "plates", "kitchen", "soldiers", "army"),
            slangNear = setOf("💅", "✨", "outfit", "fit", "look", "makeup", "hair", "slay"),
            noCue = ContextClassification.LITERAL,
            literalMeaning = "Serving food / serving someone",
            slangMeaning = "Looking amazing / showing off a great look",
            slangGloss = "looking amazing in",
            singleWordIsSlang = false
        ),
        "flex" to Rule(
            literalPatterns = listOf(
                re("\\bflex (your|my|his|her|the|those|these) (muscles?|arms?|legs?|knees?|fingers?|wrists?|biceps?|toes?|foot|feet|hips?|ankles?|calves|quads|glutes)\\b") to 3,
                re("\\bflex (time|hours|schedule|seal|tape|cable|fuel|space|room|plan|work|working|days?|spending|card|account|pass|tickets?)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(weird|big|ultimate|subtle|lowkey|highkey|nice|cool|biggest|not a|no|just a|real|major|insane|hard|wild|crazy) flex\\b") to 3,
                re("\\bflex(ing)? on (them|him|her|us|you|everyone|the haters|my|his|her|y'all|yall|em|'em)\\b") to 3,
                re("\\b(stop|quit|just|always|keep|tryna|trying to|gotta|had to|let me|lemme) flex\\b") to 2
            ),
            literalNear = setOf("gym", "yoga", "stretch", "stretching", "muscle", "muscles", "workout", "physio"),
            slangNear = setOf("rich", "money", "car", "watch", "shoes", "drip", "haters", "showing", "brag", "bragging"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Bend / tense a muscle, or flexible (flex time)",
            slangMeaning = "Show off / bragging",
            slangGloss = "show-off move"
        ),
        "clutch" to Rule(
            literalPatterns = listOf(
                re("\\bclutch (pedal|plate|bag|purse|cable|fluid|kit|repair|replacement|disc|in|out|the|her|his|my|onto|on to|at|of eggs|wallet)\\b") to 3,
                re("\\b(car|car's|bike|motorcycle|press|pressed|pressing|release|released|engage|engaged|slipping|replace|replaced|manual|broken|burnt|burned|worn|new|leather|evening) clutch\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(that was|that's|thats|so|super|mad|kinda|really|literally|absolutely|pure|straight|real|is|was|hella|lowkey|insanely|clutch or|came in) clutch\\b") to 3,
                re("\\bclutch (play|shot|save|goal|move|win|moment|plays|performance|ace|round|3|three|time|af|fr|gene|factor|catch|kill|hit|finish|ending)\\b") to 3
            ),
            literalNear = setOf("car", "gear", "gears", "pedal", "transmission", "purse", "handbag", "eggs", "mechanic", "engine", "driving", "brake"),
            slangNear = PERFORMANCE + setOf("win", "won", "last", "second", "seconds", "🔥", "💯"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Car clutch, a small handbag, or to grip tightly",
            slangMeaning = "Came through at exactly the right moment",
            slangGloss = "came through perfectly"
        ),
        "choke" to Rule(
            literalPatterns = listOf(
                re("\\bchoke (on|to death|hold|chain|point|collar|cherry|cherries|him|her|someone)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(choke|choked) (in|at|during) (the|that|this|his|her|their|our) (final|finals|game|match|exam|interview|round|clutch|moment|end|last|penalty|playoffs|series)\\b") to 4,
                re("\\b(always|totally|completely|don't|dont|didn't|didnt|gonna|going to|might|bound to|tends to|they|team|bro|he|she|you|u|we|i) choke\\b") to 1
            ),
            literalNear = setOf("food", "bone", "breathe", "breath", "breathing", "throat", "heimlich", "swallow", "airway", "cough"),
            slangNear = PERFORMANCE + setOf("lead", "pressure", "playoffs", "penalty", "lost", "lose"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Unable to breathe because something blocks the throat",
            slangMeaning = "Fail under pressure at the crucial moment",
            slangGloss = "fail under pressure",
            singleWordIsSlang = false
        ),
        "salty" to Rule(
            literalPatterns = listOf(
                re("\\b(too|very|really|so|bit|little|kinda|super)? ?salty (food|water|snack|snacks|chips|fries|popcorn|soup|taste|flavor|flavour|dish|caramel|pretzels|nuts|peanuts|sea|air|breeze|crackers|biscuits)\\b") to 3,
                re("\\b(food|water|soup|dish|chips|fries|popcorn|snack|curry|dal|sauce|ocean|sea|it|this|that) (is|was|tastes|tasted|taste|got|gets) (too |very |really |so |bit |kinda |super |a bit |a little )?salty\\b") to 2
            ),
            slangPatterns = listOf(
                re("\\bsalty (about|that|cause|because|bc|af|asf|over|ab|abt)\\b") to 3,
                re("\\b(why|why so|why you|why u|being|stay|stop being|don't be|dont be|he's|she's|hes|shes|you're|youre|ur|they're|theyre|i'm|im|still|lowkey|highkey|mad|hella|kinda) (so |still |kinda |lowkey |bit |real |mad )?salty\\b") to 2
            ),
            literalNear = setOf("salt", "taste", "tastes", "tasted", "food", "eat", "ate", "eating", "cooking", "flavor", "sweet", "sour", "spicy", "ocean", "sea"),
            slangNear = setOf("lost", "losing", "jealous", "mad", "bitter", "upset", "still", "won", "beat", "beaten", "lol", "lmao", "💀", "😂"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Tastes of salt",
            slangMeaning = "Bitter or annoyed (usually about losing)",
            slangGloss = "bitter and annoyed",
            singleWordIsSlang = false
        ),
        "pressed" to Rule(
            literalPatterns = listOf(
                re("\\bpressed (the|a|it|button|buttons|enter|send|play|down|against|into|on|for time|flowers|juice|charges|start|pause|stop|record|my|his|her|their|our|your|together|hard|firmly|up)\\b") to 3,
                re("\\b(cold|freshly|hard|firmly|accidentally|just|then|button|key|already|i|he|she) pressed\\b") to 1
            ),
            slangPatterns = listOf(
                re("\\bpressed (about|over|that|cause|because|bc|af|asf|fr|abt)\\b") to 3,
                re("\\b(so|why|he's|she's|you're|ur|youre|they're|theyre|im|i'm|why is|why are|being|stay|don't be|dont be|lowkey|highkey|real|mad|kinda|hella|not) (so |lowkey |kinda |that |mad |real )?pressed\\b") to 2
            ),
            literalNear = setOf("button", "key", "keyboard", "juice", "iron", "ironed", "shirt", "flowers", "olive", "oil", "pedal", "screen", "dough"),
            slangNear = setOf("mad", "upset", "bothered", "angry", "lol", "lmao", "💀", "😂", "why"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Pushed down / squeezed",
            slangMeaning = "Upset or bothered (over something small)",
            slangGloss = "worked up",
            singleWordIsSlang = false
        ),
        "tripping" to Rule(
            literalPatterns = listOf(
                re("\\btripping (over|up|on) (the|a|my|his|her|stairs|rock|rocks|wire|wires|cable|cables|shoelace|shoelaces|feet|foot|curb|step|steps|toys|carpet|rug|root|roots)\\b") to 3,
                re("\\btripping (hazard|the breaker|breakers|circuit)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(you|you're|youre|ur|u|u r|he's|she's|hes|shes|they're|theyre|stop|quit|im|i'm|we|be|is|are|bro|bro's|why you|why u|lowkey|deadass|y'all|yall|now|ain't|aint|not|must be) (straight )?tripping\\b") to 2,
                re("\\btripping\\W*(fr|bro|ngl|lol|lmao|💀|😭|over nothing|for no reason|rn)") to 2
            ),
            literalNear = setOf("stairs", "fell", "fall", "falling", "injured", "ankle", "knee", "slipped", "hurt"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Stumbling (almost falling)",
            slangMeaning = "Overreacting or acting irrationally",
            slangGloss = "overreacting"
        ),
        "slaps" to Rule(
            literalPatterns = listOf(
                re("\\bslaps (him|her|them|me|you|his|my|the|a|on|across|face|someone|everyone|it|back)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(this|that|it|song|track|beat|album|music|playlist|bass|sound|ost|chorus|remix|verse|tune|food|burger|pizza|place|spot|joint)( \\w+)? slaps\\b") to 2,
                re("\\bslaps\\W*(fr|bro|ngl|hard|tho|🔥|💯|ong|$)") to 2
            ),
            literalNear = setOf("face", "cheek", "wrist", "hit", "hits", "fight", "angry"),
            slangNear = MUSIC + setOf("🔥", "💯", "🎶", "🎵"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Hits with an open hand",
            slangMeaning = "Is really good (usually music or food)",
            slangGloss = "is really good"
        ),
        "drip" to Rule(
            literalPatterns = listOf(
                re("\\b(water|tap|faucet|leak|leaky|coffee|iv|irrigation|pipe|ceiling|roof|sink|rain|slow|steady|post-nasal|postnasal) drips?\\b") to 3,
                re("\\bdrips? (from|down|onto|on the|off|into|coffee|irrigation|line|tray|feed)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(the|his|her|my|ur|your|that|this|insane|crazy|so much|got|serious|immaculate|clean|fire|their|bro's|unreal) drip\\b") to 2,
                re("\\bdrip (check|is|was|go|goes|hard|too|🔥|💧|fr|insane|crazy|different|immaculate|game|god)\\b") to 2
            ),
            literalNear = setOf("water", "tap", "faucet", "leak", "leaking", "pipe", "ceiling", "roof", "sink", "rain", "iv", "hospital", "plumber", "bucket"),
            slangNear = setOf("outfit", "fit", "shoes", "jacket", "hoodie", "chain", "watch", "style", "🔥", "💧", "fresh", "clean"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Falling drops of liquid",
            slangMeaning = "Stylish clothes / a great sense of style",
            slangGloss = "style"
        ),
        "receipts" to Rule(
            literalPatterns = listOf(
                re("\\breceipts? (for|from|of) (the|my|a|your|his|her|groceries|shopping|purchase|order|payment|taxes)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(got|have|bring|brought|show|pull up|pulled up|pulled out|i have|i got|has|had|keep|kept|with|post|posted|drop|dropped) (the |all the |my |some )?receipts\\b") to 2
            ),
            literalNear = setOf("store", "shop", "shopping", "purchase", "purchased", "refund", "return", "returns", "tax", "expense", "expenses", "bill", "bills", "paid", "payment", "cashier", "printed", "print", "wallet", "groceries", "invoice", "reimbursement"),
            slangNear = setOf("screenshots", "screenshot", "ss", "proof", "texts", "chats", "said", "lying", "lied", "cap", "📸", "messages", "dms"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Proof-of-purchase slips",
            slangMeaning = "Proof, e.g. screenshots of what someone said",
            slangGloss = "proof",
            singleWordIsSlang = false
        ),
        "aura" to Rule(
            literalPatterns = listOf(
                re("\\baura (of|around|surrounding|reading|migraine|colou?r|colou?rs|photography|cleansing)\\b") to 3,
                re("\\b(migraine|epileptic|seizure|visual) aura\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\baura (points|farming|farm|\\+|-|loss|lost|gained|gain|maxxing|maxing|debt|check|is crazy|is insane|diff)\\b") to 3,
                re("(\\+|-|plus|minus|lost|losing|gained|negative|infinite|\\d+k?) ?aura\\b") to 3,
                re("\\b(so much|insane|crazy|has|have|got|ur|your|his|her|my|the|unreal|massive|zero|no) aura\\b") to 1
            ),
            literalNear = setOf("migraine", "headache", "spiritual", "energy", "chakra", "healer", "psychic"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "A visible glow or atmosphere (or a migraine warning sign)",
            slangMeaning = "Coolness / presence (\"aura points\")",
            slangGloss = "coolness"
        ),
        "feral" to Rule(
            literalPatterns = listOf(re("\\bferal (cat|cats|dog|dogs|pig|pigs|hog|hogs|horse|horses|animal|animals|kitten|kittens|colony|colonies|population|pigeons|goats|chickens|parrots)\\b") to 4),
            slangPatterns = listOf(re("\\b(go|going|went|gone|getting|got|am|i'm|im|was|so|lowkey|literally|actually|totally|absolutely|act|acting|i go|turns me|made me|makes me|making me|i'm going|im going) feral\\b") to 3),
            literalNear = setOf("cat", "cats", "dog", "dogs", "animal", "animals", "wild", "stray", "strays", "shelter"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Wild (an untamed animal)",
            slangMeaning = "Going wild / losing control (in excitement)",
            slangGloss = "losing it"
        ),
        "glazing" to Rule(
            literalPatterns = listOf(re("\\bglazing (the|a) (donuts?|doughnuts?|cake|ham|pottery|pot|pots|bowl|bowls|ceramics?|window|windows|tiles?|carrots|chicken|salmon|pastry|pastries)\\b") to 4),
            slangPatterns = listOf(
                re("\\bglazing (him|her|them|that|this|my|ur|your|his|every|over|so hard|too much|ronaldo|messi|bro)\\b") to 2,
                re("\\b(stop|quit|always|keep|you're|youre|ur|he's|she's|bro is|bro's|why are you|why you|why u) glazing\\b") to 3
            ),
            literalNear = setOf("donut", "donuts", "doughnut", "cake", "ham", "pottery", "ceramic", "ceramics", "kiln", "sugar", "icing", "honey", "window", "windows", "glass", "paint", "baking"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Coating something with a glaze",
            slangMeaning = "Over-praising someone",
            slangGloss = "over-praising"
        ),
        "zesty" to Rule(
            literalPatterns = listOf(re("\\bzesty (lemon|lime|orange|citrus|sauce|flavor|flavour|dressing|salad|taste|dish|marinade|chicken|fish|chips|salsa|soup|drink|kick)\\b") to 4),
            slangPatterns = listOf(re("\\b(kinda|lowkey|bit|little|so|real|mad|lil|he's|hes|he is|that's|thats|acting|lookin|looking|being|bro|bro is|hella) zesty\\b") to 2),
            literalNear = setOf("lemon", "lime", "orange", "citrus", "sauce", "flavor", "flavour", "dressing", "salad", "taste", "tastes", "dish", "spice", "spicy", "marinade", "food", "chicken", "fish", "zest", "recipe"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Full of tangy flavour",
            slangMeaning = "Flamboyant or acting a bit extra",
            slangGloss = "flamboyant"
        ),
        "ratio" to Rule(
            literalPatterns = listOf(
                re("\\bratio (of|between|is|was|to|for|analysis|test|scale)\\b") to 3,
                re("\\b(the|a|this|that|golden|aspect|debt|price|signal|student|teacher|male|female|gender|sex|win|kd|k/d|odds|sharpe|current|quick|expense|loss|mixing|compression|contrast|screen|\\d+:\\d+|\\d+ to \\d+) ratio\\b") to 3
            ),
            slangPatterns = listOf(
                re("^ratio\\b") to 3,
                re("\\bratio\\W*(\\+|bozo|l\\b|you fell off|fell off|\\+ l|and)") to 3,
                re("\\b(got|get|getting|just got|you got|he got|she got|been|getting) ratio(ed|'d)?\\b") to 3
            ),
            literalNear = setOf("percent", "%", "fraction", "divide", "proportion", "numerator", "denominator", "calculate", "math", "maths", "formula", "average"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "A proportion between two numbers",
            slangMeaning = "A reply getting more likes than the post (a public \"L\")",
            slangGloss = "outdone in replies"
        ),
        "snatched" to Rule(
            literalPatterns = listOf(
                re("\\bsnatched (my|his|her|the|a|it|from|away|up|out of|phone|bag|purse|wallet|chain|their|our|your|them|him|me)\\b") to 3
            ),
            slangPatterns = listOf(
                re("\\b(waist|wig|face|look|makeup|hair|body|edges|lewk|outfit|fit|brows|jawline)( is| was| be| got| looking| look| looks| so| totally| completely| absolutely| literally)? (so |totally |completely |absolutely |literally )?snatched\\b") to 3,
                re("\\b(so|totally|completely|absolutely|literally|lowkey) snatched\\b") to 2
            ),
            literalNear = setOf("thief", "stole", "stolen", "robbed", "robbery", "police", "grabbed", "chain", "phone", "bag", "purse", "wallet", "bike"),
            slangNear = setOf("💅", "✨", "🔥", "waist", "wig", "makeup", "look", "outfit"),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Grabbed or stolen",
            slangMeaning = "Looking flawless",
            slangGloss = "looking flawless",
            singleWordIsSlang = false
        ),
        "lock in" to Rule(
            literalPatterns = listOf(
                re("\\block in (the|a|your|my|our|rates?|prices?|deal|answer|answers|choice|order|gains|profits?|position|savings|that price)\\b") to 3
            ),
            slangPatterns = listOf(re("\\b(time to|need to|gotta|got to|have to|i'll|ill|let's|lets|i'm gonna|im gonna|finna|tryna|we|bro|must|should|just) lock in\\b") to 2),
            slangNear = setOf("grind", "gym", "exam", "exams", "study", "studying", "focus", "finals", "season", "fr", "frfr", "semester", "work", "goals"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Fix something in place (a price, a rate, an answer)",
            slangMeaning = "Get fully focused and serious",
            slangGloss = "get fully focused"
        ),
        "locked in" to Rule(
            literalPatterns = listOf(
                re("\\blocked in (the|a|my|his|her|their|our|your) (room|car|house|bathroom|basement|cell|jail|prison|closet|office|cage|trunk|elevator|lift|toilet|attic|garage|cupboard|shed)\\b") to 4,
                re("\\b(rate|rates|price|prices|deal|answer|contract) (is |was |got |are )?locked in\\b") to 3
            ),
            slangPatterns = listOf(re("\\b(i'm|im|i am|we're|were|he's|she's|you're|ur|so|fully|completely|been|stay|staying|get|getting|got|deadass|lowkey) locked in\\b") to 2),
            slangNear = setOf("grind", "gym", "exam", "exams", "study", "studying", "focus", "finals", "season", "fr", "frfr", "semester", "goals"),
            noCue = ContextClassification.SLANG,
            literalMeaning = "Trapped inside, or fixed in place",
            slangMeaning = "Fully focused and serious",
            slangGloss = "fully focused"
        ),
        "op" to Rule(
            slangPatterns = listOf(
                re("\\b(so|too|kinda|super|very|mad|is|are|that's|thats|really|way too|lowkey|hella|broken and|was|absolutely|lowk) op\\b") to 3,
                re("\\bop (said|says|is|was|asked|posted|here|delivers|didn't|did)\\b") to 3
            ),
            noCue = ContextClassification.AMBIGUOUS,
            literalMeaning = "Operation / op (as in surgery or an op-ed)",
            slangMeaning = "Overpowered, or the original poster",
            upperCaseIsSlang = true,
            singleWordIsSlang = false
        )
    )
}
