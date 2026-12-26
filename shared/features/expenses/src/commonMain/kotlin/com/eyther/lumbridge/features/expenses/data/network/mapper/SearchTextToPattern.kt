package com.eyther.lumbridge.features.expenses.data.network.mapper

private const val REGEX_CHARACTERS = ".[(){}*+?|$"

/**
 * A regular expression that finds this text as it was typed, for PostgREST's `imatch`. A character
 * with a meaning of its own goes in a bracket, not behind a backslash, which PostgREST reads
 * differently in quoted and unquoted values. The two a bracket cannot hold match any character.
 */
internal fun String.toSearchPattern(): String =
    map { character ->
        when (character) {
            in REGEX_CHARACTERS -> "[$character]"
            '\\', '^' -> "."
            else -> character.toString()
        }
    }
        .joinToString(separator = "")
