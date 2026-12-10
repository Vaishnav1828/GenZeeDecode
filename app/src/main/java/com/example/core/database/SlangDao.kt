package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SlangDao {
    @Query("SELECT * FROM slang_entries ORDER BY term ASC")
    fun getAllEntries(): Flow<List<SlangEntry>>

    @Query("SELECT * FROM slang_entries ORDER BY term ASC")
    suspend fun getAllEntriesSync(): List<SlangEntry>

    @Query("SELECT * FROM slang_entries WHERE normalizedTerm = :term LIMIT 1")
    suspend fun findByNormalizedTerm(term: String): SlangEntry?

    @Query("SELECT * FROM slang_entries WHERE normalizedTerm IN (:terms)")
    suspend fun findByNormalizedTerms(terms: List<String>): List<SlangEntry>

    @Query("SELECT * FROM slang_entries WHERE term LIKE '%' || :query || '%' OR fullForm LIKE '%' || :query || '%' OR genZMeaning LIKE '%' || :query || '%' ORDER BY term ASC")
    fun search(query: String): Flow<List<SlangEntry>>

    @Query("SELECT * FROM slang_entries WHERE category = :category ORDER BY term ASC")
    fun getByCategory(category: String): Flow<List<SlangEntry>>

    @Query("SELECT COUNT(*) FROM slang_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<SlangEntry>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: SlangEntry): Long

    @Query("DELETE FROM slang_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}
