package com.eyther.lumbridge.features.expenses.data.network.mapper

import com.eyther.lumbridge.features.expenses.domain.model.accentedVariants
import com.eyther.lumbridge.features.expenses.domain.model.toSearchText

private const val REGEX_CHARACTERS = "\\^.[](){}*+?|$"

/**
 * A regular expression for PostgREST's `imatch` that finds this text as typed, whatever its
 * accents. The group around it matters: its brackets make the SDK quote the value, and PostgREST
 * only reads the SDK's doubled backslashes as single ones inside quotes.
 */
internal fun String.toSearchPattern(): String =
    toSearchText()
        .map { letter ->
            val variants = letter.accentedVariants()

            when {
                letter in REGEX_CHARACTERS -> "\\$letter"
                variants.isNotEmpty() -> "[$letter$variants]"
                else -> letter.toString()
            }
        }
        .joinToString(separator = "", prefix = "(?:", postfix = ")")
