package com.example.core.database

import kotlinx.coroutines.flow.Flow

class SlangRepository(private val slangDao: SlangDao) {

    val allEntries: Flow<List<SlangEntry>> = slangDao.getAllEntries()

    suspend fun getAllEntriesSync(): List<SlangEntry> = slangDao.getAllEntriesSync()

    suspend fun findByNormalizedTerm(term: String): SlangEntry? =
        slangDao.findByNormalizedTerm(term)

    suspend fun findByNormalizedTerms(terms: List<String>): List<SlangEntry> =
        slangDao.findByNormalizedTerms(terms)

    fun search(query: String): Flow<List<SlangEntry>> =
        slangDao.search(query)

    fun getByCategory(category: String): Flow<List<SlangEntry>> =
        slangDao.getByCategory(category)

    suspend fun insert(entry: SlangEntry): Long =
        slangDao.insert(entry)

    suspend fun deleteById(id: Long) =
        slangDao.deleteById(id)

    suspend fun resetToDefaults() {
        slangDao.insertAll(DefaultSlangData.getInitialEntries())
    }
}
