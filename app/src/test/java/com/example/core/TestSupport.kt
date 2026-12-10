package com.example.core

import com.example.core.ai.AIExplanationResult
import com.example.core.ai.AiInterpreter
import com.example.core.database.DefaultSlangData
import com.example.core.database.SlangEntry
import com.example.core.database.SlangLookup
import com.example.core.detection.CommonWords
import java.io.File

/** In-memory dictionary with the real default data, so tests exercise the shipped entries. */
class FakeLookup(entries: List<SlangEntry> = DefaultSlangData.getInitialEntries()) : SlangLookup {
    private val byTerm = entries.associateBy { it.normalizedTerm }
    override suspend fun find(normalizedTerm: String) = byTerm[normalizedTerm]
    override suspend fun findAll(normalizedTerms: Collection<String>) =
        normalizedTerms.mapNotNull { t -> byTerm[t]?.let { t to it } }.toMap()
    override suspend fun multiWordPhrases() = byTerm.keys.filter { it.contains(' ') }
}

/** Records every call so tests can assert "Gemini was NOT called". */
class FakeAi(
    var available: Boolean = true,
    var response: (String, List<String>) -> Result<AIExplanationResult> = { _, _ ->
        Result.success(AIExplanationResult(emptyList(), "AI explanation"))
    }
) : AiInterpreter {
    val calls = mutableListOf<Pair<String, List<String>>>()
    override fun isAvailable() = available
    override suspend fun interpret(text: String, focusTerms: List<String>): Result<AIExplanationResult> {
        calls.add(text to focusTerms)
        return response(text, focusTerms)
    }
}

object TestWords {
    /** Loads the shipped common-word list (unit tests run with the module dir as working dir). */
    fun ensureLoaded() {
        if (CommonWords.isLoaded) return
        val candidates = listOf(
            File("src/main/assets/common_words_en.txt"),
            File("app/src/main/assets/common_words_en.txt")
        )
        candidates.firstOrNull { it.exists() }?.useLines { CommonWords.load(it) }
    }
}
