package com.example.startercode

object SearchQueryValidator {
    fun normalizeQuery(rawQuery: String?): String? {
        val trimmed = rawQuery?.trim().orEmpty()
        return trimmed.takeIf { it.isNotEmpty() }
    }

    fun isValidQuery(rawQuery: String?): Boolean = normalizeQuery(rawQuery) != null
}
