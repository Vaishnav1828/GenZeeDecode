package com.example.core.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

/**
 * The single entry point to the slang database. Everything (keyboard, decoder, dashboard,
 * dictionary screen) goes MessageDecoder → SlangRepository → SlangDao → SlangDatabase.
 *
 * Responsibilities:
 *  - Seeds the default dictionary exactly once per process, without duplicating rows and without
 *    overwriting the user's custom entries ([ensureSeeded]).
 *  - Keeps a small in-memory cache so live typing doesn't hit SQLite on every keystroke.
 */
class SlangRepository(private val slangDao: SlangDao) : SlangLookup {

    private val seedMutex = Mutex()
    @Volatile private var seeded = false

    private val memoryCache = ConcurrentHashMap<String, SlangEntry>()
    private val negativeCache: MutableSet<String> = Collections.newSetFromMap(ConcurrentHashMap())
    @Volatile private var phraseCache: List<String>? = null

    val allEntries: Flow<List<SlangEntry>> = slangDao.getAllEntries()

    /**
     * Inserts any default entries that are missing. Uses INSERT OR IGNORE on the unique
     * normalizedTerm index, so it never duplicates rows and never replaces user edits.
     * New default terms shipped in an app update are added the next time this runs.
     */
    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            slangDao.insertAllIgnoringExisting(DefaultSlangData.getInitialEntries())
            seeded = true
            invalidateCaches()
        }
    }

    override suspend fun find(normalizedTerm: String): SlangEntry? {
        if (normalizedTerm.isBlank()) return null
        memoryCache[normalizedTerm]?.let { return it }
        if (normalizedTerm in negativeCache) return null
        ensureSeeded()
        val fromDb = slangDao.findByNormalizedTerm(normalizedTerm)
        if (fromDb != null) {
            memoryCache[normalizedTerm] = fromDb
        } else if (negativeCache.size < 5000) {
            negativeCache.add(normalizedTerm)
        }
        return fromDb
    }

    override suspend fun findAll(normalizedTerms: Collection<String>): Map<String, SlangEntry> {
        val wanted = normalizedTerms.filter { it.isNotBlank() }.toSet()
        if (wanted.isEmpty()) return emptyMap()
        val result = HashMap<String, SlangEntry>()
        val toQuery = mutableListOf<String>()
        for (t in wanted) {
            val cached = memoryCache[t]
            when {
                cached != null -> result[t] = cached
                t in negativeCache -> Unit
                else -> toQuery.add(t)
            }
        }
        if (toQuery.isNotEmpty()) {
            ensureSeeded()
            // SQLite limits bound parameters; chunk to stay well under it.
            val found = toQuery.chunked(500).flatMap { slangDao.findByNormalizedTerms(it) }
                .associateBy { it.normalizedTerm }
            for (t in toQuery) {
                val e = found[t]
                if (e != null) {
                    memoryCache[t] = e
                    result[t] = e
                } else if (negativeCache.size < 5000) {
                    negativeCache.add(t)
                }
            }
        }
        return result
    }

    override suspend fun multiWordPhrases(): List<String> {
        phraseCache?.let { return it }
        ensureSeeded()
        val phrases = slangDao.getMultiWordTerms()
        phraseCache = phrases
        return phrases
    }

    suspend fun getAllEntriesSync(): List<SlangEntry> = slangDao.getAllEntriesSync()

    suspend fun findByNormalizedTerm(term: String): SlangEntry? = find(term)

    fun search(query: String): Flow<List<SlangEntry>> = slangDao.search(query)

    fun getByCategory(category: String): Flow<List<SlangEntry>> = slangDao.getByCategory(category)

    suspend fun insert(entry: SlangEntry): Long {
        val id = slangDao.insert(entry)
        invalidateCaches()
        return id
    }

    suspend fun deleteById(id: Long) {
        slangDao.deleteById(id)
        invalidateCaches()
    }

    /** Restores any default entries that were deleted. Custom entries are kept. */
    suspend fun resetToDefaults() {
        slangDao.insertAllIgnoringExisting(DefaultSlangData.getInitialEntries())
        invalidateCaches()
    }

    private fun invalidateCaches() {
        memoryCache.clear()
        negativeCache.clear()
        phraseCache = null
    }
}
