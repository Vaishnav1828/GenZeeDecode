package com.example.core

import com.example.core.database.DefaultSlangData
import com.example.core.database.SlangDao
import com.example.core.database.SlangEntry
import com.example.core.database.SlangRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** Spec 18.3 + 18.8: one seeding path, no duplicates, user edits kept, lookups cached. */
class SlangRepositoryTest {

    /** Minimal in-memory DAO that mimics the unique index on normalizedTerm. */
    private class FakeDao : SlangDao {
        val rows = linkedMapOf<String, SlangEntry>()
        var seedCalls = 0
        var singleLookups = 0
        private val flow = MutableStateFlow<List<SlangEntry>>(emptyList())

        override fun getAllEntries(): Flow<List<SlangEntry>> = flow
        override suspend fun getAllEntriesSync() = rows.values.toList()
        override suspend fun findByNormalizedTerm(term: String): SlangEntry? { singleLookups++; return rows[term] }
        override suspend fun findByNormalizedTerms(terms: List<String>) = terms.mapNotNull { rows[it] }
        override fun search(query: String): Flow<List<SlangEntry>> = flow
        override fun getByCategory(category: String): Flow<List<SlangEntry>> = flow
        override suspend fun count() = rows.size
        override suspend fun insertAll(entries: List<SlangEntry>) { entries.forEach { rows[it.normalizedTerm] = it } }
        override suspend fun insertAllIgnoringExisting(entries: List<SlangEntry>): List<Long> {
            seedCalls++
            return entries.map { e -> if (rows.containsKey(e.normalizedTerm)) -1L else { rows[e.normalizedTerm] = e; 1L } }
        }
        override suspend fun getMultiWordTerms() = rows.keys.filter { it.contains(' ') }
        override suspend fun insert(entry: SlangEntry): Long { rows[entry.normalizedTerm] = entry; return 1 }
        override suspend fun deleteById(id: Long) {}
    }

    @Test fun `seeding runs once and never duplicates or overwrites`() = runTest {
        val dao = FakeDao()
        dao.rows["ngl"] = SlangEntry(term = "NGL", normalizedTerm = "ngl", category = "abbreviation", genZMeaning = "my custom meaning", isCustom = true)
        val repo = SlangRepository(dao)

        repo.ensureSeeded()
        repo.ensureSeeded()
        repo.find("fr")

        assertEquals(1, dao.seedCalls)
        assertEquals(DefaultSlangData.getInitialEntries().map { it.normalizedTerm }.distinct().size, dao.rows.size)
        assertEquals("my custom meaning", dao.rows["ngl"]!!.genZMeaning)
    }

    @Test fun `default data has no duplicate terms`() {
        val terms = DefaultSlangData.getInitialEntries().map { it.normalizedTerm }
        assertEquals(terms.size, terms.toSet().size)
    }

    @Test fun `repeated lookups are served from memory`() = runTest {
        val dao = FakeDao()
        val repo = SlangRepository(dao)
        repeat(5) { assertNotNull(repo.find("ngl")) }
        repeat(5) { repo.find("notaword") }
        assertEquals(2, dao.singleLookups)
    }
}
