package com.eyther.lumbridge.features.expenses.domain.model

private val LETTER_VARIANTS = mapOf(
    'a' to "àáâãäå",
    'c' to "ç",
    'e' to "èéêë",
    'i' to "ìíîï",
    'n' to "ñ",
    'o' to "òóôõöø",
    'u' to "ùúûü",
)
private val COMBINING_MARKS = '\u0300'..'\u036F' // Accents some keyboards send after their letter.

/** Accented forms that count as this plain, lower-case letter when searching; empty for others. */
internal fun Char.accentedVariants(): String = LETTER_VARIANTS[this].orEmpty()

/** The text in lower case without accents, so "Água" and "agua" are searched as the same. */
internal fun String.toSearchText(): String =
    filterNot { it in COMBINING_MARKS }
        .map { it.lowercaseChar().plainLetter() }
        .joinToString(separator = "")

private fun Char.plainLetter(): Char =
    LETTER_VARIANTS.entries.firstOrNull { (_, accented) -> this in accented }?.key ?: this
