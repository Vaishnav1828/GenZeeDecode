package com.example.core.decoder

import com.example.core.ai.AIExplanationResult
import com.example.core.ai.AiError
import com.example.core.ai.AiInterpreter
import com.example.core.cache.ResultCache
import com.example.core.database.SlangLookup
import com.example.core.detection.CommonWords
import com.example.core.detection.SlangDetector
import com.example.core.model.AiStatus
import com.example.core.model.ContextClassification
import com.example.core.model.DecodeResult
import com.example.core.model.DetectedTerm
import com.example.core.preprocessing.TextNormalizer
import com.example.core.preprocessing.Tokenizer
import kotlinx.coroutines.CancellationException

/**
 * Coordinates the local-first pipeline:
 *
 *   cache → normalize/tokenize → SlangDetector (dictionary via SlangRepository)
 *         → ContextResolver (per sentence) → confident? → local explanation
 *                                          → uncertain/unknown? → Gemini (if allowed) → validate → merge
 *
 * Live typing calls [detectLive] (never touches the network). The ✨ Explain button calls
 * [decodeMessage], which may use Gemini, but only when [AiFallbackPolicy] says local knowledge
 * isn't enough.
 */
class MessageDecoder(
    private val lookup: SlangLookup,
    private val slangDetector: SlangDetector = SlangDetector(lookup),
    private val aiClient: AiInterpreter? = null,
    private val cache: ResultCache = ResultCache.shared
) {

    /** Live suggestions for the sentence being typed. Local only, cached per sentence. */
    suspend fun detectLive(textBeforeCursor: String, maxTerms: Int = 3): List<DetectedTerm> {
        val sentence = SlangDetector.currentSentence(textBeforeCursor) ?: return emptyList()
        val key = ResultCache.keyFor(sentence, "live")
        cache.getLiveTerms(key)?.let { return it }
        val terms = slangDetector.detect(sentence).sortedByDescending { it.startIndex }.take(maxTerms)
        cache.putLiveTerms(key, terms)
        return terms
    }

    suspend fun decodeMessage(rawText: String, allowAiFallback: Boolean = true): DecodeResult {
        val trimmed = Tokenizer.normalizeApostrophes(rawText.trim()).take(MAX_MESSAGE_CHARS)
        if (trimmed.isEmpty()) {
            return DecodeResult(
                originalText = rawText,
                detectedTerms = emptyList(),
                plainEnglish = "",
                overallConfidence = 100,
                processingSource = "empty_input"
            )
        }

        val aiUsable = allowAiFallback && aiClient?.isAvailable() == true
        val cacheKey = ResultCache.keyFor(trimmed, if (aiUsable) "ai" else "local")
        cache.getDecodeResult(cacheKey)?.let { return it }

        // 1-2. Local detection + context resolution.
        val localTerms = slangDetector.detect(trimmed)
        val unknownTokens = findPotentialUnknownTokens(trimmed, localTerms)
        val decision = AiFallbackPolicy.decide(localTerms, unknownTokens)
        val localPlain = composeLocalPlainEnglish(trimmed, localTerms)

        val localResult = DecodeResult(
            originalText = trimmed,
            detectedTerms = localTerms,
            plainEnglish = localPlain,
            overallConfidence = overallConfidence(localTerms),
            processingSource = if (localTerms.any { it.source == "context_resolver" }) "local_context" else "local_database",
            aiStatus = AiStatus.NOT_NEEDED
        )

        // 3. Decide on AI.
        val result = when {
            !decision.needsAi -> localResult
            !allowAiFallback -> localResult.copy(aiStatus = AiStatus.SKIPPED)
            !aiUsable -> localResult.copy(aiStatus = AiStatus.NOT_CONFIGURED)
            else -> {
                val ai = try {
                    aiClient!!.interpret(trimmed, decision.focusTerms)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(AiError.Malformed("unexpected error"))
                }
                ai.fold(
                    onSuccess = { mergeAiResult(localResult, it) },
                    onFailure = { localResult.copy(aiStatus = statusFor(it)) }
                )
            }
        }

        // 4. Cache only stable outcomes. Offline/failed results are not cached, so a retry can use AI.
        if (result.aiStatus in CACHEABLE) cache.putDecodeResult(cacheKey, result)
        return result
    }

    /**
     * Merges a validated AI answer into the local result:
     *  - confident local meanings are kept (local knowledge wins when it's sure);
     *  - uncertain local meanings are replaced by the AI's reading, including AMBIGUOUS;
     *  - new expressions the AI found are added.
     */
    internal fun mergeAiResult(local: DecodeResult, ai: AIExplanationResult): DecodeResult {
        val merged = local.detectedTerms.toMutableList()
        for (aiTerm in ai.terms) {
            val i = merged.indexOfFirst {
                it.term.equals(aiTerm.term, true) || it.originalMatchedText.equals(aiTerm.term, true)
            }
            if (i >= 0) {
                val existing = merged[i]
                val localUncertain = existing.classification == ContextClassification.AMBIGUOUS ||
                    existing.confidence < com.example.core.context.ContextResolver.CONFIDENT_THRESHOLD
                if (localUncertain) {
                    merged[i] = existing.copy(
                        meaning = aiTerm.meaning,
                        classification = aiTerm.classification,
                        confidence = aiTerm.confidence,
                        alternativeMeanings = aiTerm.alternativeMeanings.ifEmpty { existing.alternativeMeanings },
                        source = "gemini_ai",
                        fullForm = existing.fullForm.takeIf { aiTerm.classification == ContextClassification.SLANG }
                    )
                }
            } else if (aiTerm.classification != ContextClassification.LITERAL) {
                merged.add(aiTerm)
            }
        }
        val visible = merged.filter { it.classification != ContextClassification.LITERAL }
        return local.copy(
            detectedTerms = visible,
            plainEnglish = ai.plainEnglish ?: composeLocalPlainEnglish(local.originalText, visible),
            overallConfidence = overallConfidence(visible),
            processingSource = "hybrid_local_ai",
            aiStatus = AiStatus.USED
        )
    }

    /**
     * Words that might be *new* slang the dictionary doesn't know. Ordinary English words, names
     * and numbers are excluded so Gemini isn't called for "match" or "dinner".
     */
    internal suspend fun findPotentialUnknownTokens(text: String, detected: List<DetectedTerm> = emptyList()): List<String> {
        val candidates = mutableListOf<String>()
        // Words inside an already-detected phrase ("left no crumbs") are not unknown.
        val covered = detected.filter { it.startIndex >= 0 }
            .map { it.startIndex until it.startIndex + it.originalMatchedText.length }
        for ((offset, sentence) in Tokenizer.splitSentences(text)) {
            val tokens = Tokenizer.tokenize(sentence).filter { t ->
                !t.isEmoji && covered.none { r -> (offset + t.startIndex) in r }
            }
            val known = lookup.findAll(tokens.map { it.normalizedText }).keys
            for ((i, token) in tokens.withIndex()) {
                val norm = token.normalizedText
                val raw = token.rawText
                if (norm.length !in 2..15 || norm in known) continue
                if (norm.all { it.isDigit() }) continue
                if (!norm.all { it.isLetterOrDigit() || it == '\'' }) continue

                val isAllCaps = raw.length in 2..6 && raw.all { it.isUpperCase() || it.isDigit() } && raw.any { it.isLetter() }
                val mixesDigits = norm.any { it.isDigit() } && norm.any { it.isLetter() } // gr8, l8r
                val isElongated = TextNormalizer.normalizeRepeatedCharacters(raw.lowercase()) != raw.lowercase()
                val looksLikeName = i > 0 && raw.first().isUpperCase() && raw.drop(1).all { it.isLowerCase() }

                val unknown = when {
                    isAllCaps -> !CommonWords.isCommon(norm) && norm !in COMMON_ACRONYMS
                    mixesDigits -> true
                    looksLikeName -> false
                    else -> !CommonWords.isCommon(norm) && !(isElongated && CommonWords.isCommon(norm))
                }
                if (unknown) candidates.add(norm)
            }
        }
        return candidates.distinct().take(3)
    }

    /**
     * Offline plain-English version: each expression is replaced by the gloss for *its contextual
     * meaning*. Ambiguous expressions are left as written and explained in a note, so uncertainty
     * is shown instead of hidden.
     */
    internal fun composeLocalPlainEnglish(text: String, terms: List<DetectedTerm>): String {
        if (terms.isEmpty()) return text

        val sb = StringBuilder()
        var cursor = 0
        val notes = mutableListOf<String>()
        for (t in terms.filter { it.startIndex >= 0 }.sortedBy { it.startIndex }) {
            if (t.startIndex < cursor || t.startIndex + t.originalMatchedText.length > text.length) continue
            val gloss = t.inlineGloss
            when {
                t.classification == ContextClassification.SLANG && gloss != null -> {
                    sb.append(text, cursor, t.startIndex).append(gloss)
                    cursor = t.startIndex + t.originalMatchedText.length
                }
                t.classification == ContextClassification.AMBIGUOUS -> {
                    val options = t.alternativeMeanings.takeIf { it.size >= 2 }
                        ?.joinToString(" or ") { it.replaceFirstChar { c -> c.lowercase() } }
                        ?: t.meaning.replaceFirstChar { c -> c.lowercase() }
                    notes.add("\"${t.originalMatchedText}\" is unclear here: it could mean $options.")
                }
                else -> notes.add("\"${t.originalMatchedText}\" means ${t.meaning.replaceFirstChar { c -> c.lowercase() }.trimEnd('.')}.")
            }
        }
        sb.append(text.substring(cursor.coerceAtMost(text.length)))

        var sentence = sb.toString().replace(Regex("\\s+"), " ").replace(Regex("\\s+([,.!?])"), "$1").trim()
        sentence = sentence.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        return (listOf(sentence) + notes).joinToString(" ").trim()
    }

    private fun overallConfidence(terms: List<DetectedTerm>): Int =
        if (terms.isEmpty()) 95 else terms.map { it.confidence }.average().toInt()

    private fun statusFor(error: Throwable): AiStatus = when (error) {
        is AiError.NotConfigured -> AiStatus.NOT_CONFIGURED
        is AiError.Offline, is AiError.Timeout -> AiStatus.OFFLINE
        is AiError.RateLimited -> AiStatus.RATE_LIMITED
        else -> AiStatus.FAILED
    }

    companion object {
        private const val MAX_MESSAGE_CHARS = 1000
        private val CACHEABLE = setOf(AiStatus.NOT_NEEDED, AiStatus.USED, AiStatus.SKIPPED, AiStatus.NOT_CONFIGURED)
        private val COMMON_ACRONYMS = setOf(
            "ok", "tv", "usa", "uk", "us", "eu", "pm", "am", "ai", "id", "pc", "ceo", "faq", "pdf", "url", "gps",
            "dj", "mc", "nba", "nfl", "fifa", "ipl", "bbc", "cnn", "nasa", "un", "covid", "ac", "dc", "mr", "mrs", "dr"
        )
    }
}
