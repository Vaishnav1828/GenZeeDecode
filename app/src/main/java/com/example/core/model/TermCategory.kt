package com.example.core.model

enum class TermCategory(val displayName: String) {
    ABBREVIATION("Abbreviation"),
    GEN_Z_EXPRESSION("Gen-Z Expression"),
    CONTEXTUAL_EXPRESSION("Contextual Expression"),
    EMOJI("Emoji Slang"),
    PHRASE("Slang Phrase"),
    UNKNOWN("Internet Slang");

    companion object {
        fun fromString(value: String): TermCategory {
            return entries.firstOrNull { 
                it.name.equals(value, ignoreCase = true) || 
                it.displayName.equals(value, ignoreCase = true) 
            } ?: UNKNOWN
        }
    }
}
