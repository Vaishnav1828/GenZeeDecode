package com.example.core.database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.core.model.TermCategory

@Entity(
    tableName = "slang_entries",
    indices = [
        Index(value = ["normalizedTerm"], unique = true),
        Index(value = ["category"])
    ]
)
data class SlangEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val term: String,
    val normalizedTerm: String,
    val category: String, // abbreviation, gen_z_expression, contextual_expression, emoji, phrase
    val fullForm: String? = null,
    val literalMeaning: String? = null,
    val genZMeaning: String,
    val examples: String? = null,
    val confidence: Double = 0.95,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toTermCategory(): TermCategory = TermCategory.fromString(category)
}
