package com.eyther.lumbridge.features.expenses.domain.model

import com.eyther.lumbridge.core.domain.deviceLanguageTag
import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.expenses.domain.errors.ExpenseError

/** Money is stored in minor units, in a household currency or a two-decimal travel currency. */
data class MoneyDomain(val minorUnits: Long, val currency: String) {

    init {
        requireDomain(TravelCurrencyDomain.isSupported(currency)) {
            ExpenseError.UnsupportedCurrency()
        }
    }

    fun inputText(): String =
        "${minorUnits / 100}.${(minorUnits % 100).toString().padStart(2, '0')}"

    fun formatted(): String {
        val negative = minorUnits < 0
        return (if (negative) "−" else "") + formattedMagnitude()
    }

    /**
     * Uses the decimal representation instead of negation, which would overflow for Long.MIN_VALUE.
     */
    fun formattedMagnitude(): String =
        withSymbol(number = digits.dropLast(2) + decimalSeparator() + digits.takeLast(2))

    /** For large round sums, such as a savings goal: €4,000 rather than €4000.00. */
    fun formattedShort(): String {
        val sign = if (minorUnits < 0) "−" else ""
        val cents = digits.takeLast(2)
        val decimals = if (cents == "00") "" else decimalSeparator() + cents
        return sign + withSymbol(number = groupedThousands() + decimals)
    }

    private val digits: String
        get() = minorUnits.toString().removePrefix("-").padStart(3, '0')

    private fun groupedThousands(): String {
        val separator = if (symbolFollowsAmount()) NO_BREAK_SPACE else ","
        // Grouped from the end, where the thousands start.
        return digits.dropLast(2).reversed().chunked(3).joinToString(separator).reversed()
    }

    private fun decimalSeparator(): String = if (symbolFollowsAmount()) "," else "."

    // Portuguese writes the amount first, with a decimal comma: 26,33 €.
    private fun withSymbol(number: String): String {
        val symbol = symbol(currency)
        return when {
            symbolFollowsAmount() -> number + NO_BREAK_SPACE + symbol
            symbol == currency -> "$symbol $number"
            else -> symbol + number
        }
    }

    companion object {
        const val MAX_MINOR_UNITS = 100_000_000_000L
        private const val NO_BREAK_SPACE = "\u00A0"

        /** The sign people know a currency by, or its code when it has no sign of its own. */
        fun symbol(currency: String): String =
            when (currency) {
                "EUR" -> "€"
                "GBP" -> "£"
                "USD" -> "$"
                else -> currency
            }

        /** Whether this device's language writes the amount before the currency. */
        fun symbolFollowsAmount(): Boolean = deviceLanguageTag().startsWith("pt")

        fun parseShare(text: String, currency: String): MoneyDomain {
            if (Regex("0+(?:[.,]0{1,2})?").matches(text.trim())) {
                return MoneyDomain(minorUnits = 0, currency = currency)
            }
            return parse(text = text, currency = currency)
        }

        fun parse(text: String, currency: String): MoneyDomain {
            val clean = text.trim().replace(',', '.')
            requireDomain(Regex("[0-9]+(?:[.][0-9]{1,2})?").matches(clean)) {
                ExpenseError.InvalidAmountPrecision()
            }
            val pieces = clean.split('.')
            val whole = pieces.first().toLongOrNull() ?: throw ExpenseError.AmountTooLarge()
            requireDomain(whole <= MAX_MINOR_UNITS / 100) { ExpenseError.AmountTooLarge() }
            val minor = whole * 100 + pieces.getOrElse(1) { "" }.padEnd(2, '0').toLong()
            requireDomain(minor <= MAX_MINOR_UNITS) { ExpenseError.AmountTooLarge() }
            requireDomain(minor > 0) { ExpenseError.AmountNotPositive() }
            return MoneyDomain(minorUnits = minor, currency = currency)
        }
    }
}
