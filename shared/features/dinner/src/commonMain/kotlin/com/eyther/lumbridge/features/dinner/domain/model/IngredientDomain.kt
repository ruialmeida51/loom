package com.eyther.lumbridge.features.dinner.domain.model

import kotlin.math.round

/** @param amount In the cook's own words, such as "400 g" or "a handful". */
data class IngredientDomain(val name: String, val amount: String = "") {
    // Two spellings of one thing, so nothing is bought twice.
    val key: String = name.trim().lowercase()

    /** Scales the number an amount starts with; "a handful" stays a handful. */
    fun scaled(from: Int, to: Int): IngredientDomain {
        val number = LeadingNumber.find(amount)
        if (from == to || from < 1 || number == null) return this
        val value = number.value.replace(',', '.').toDouble() * to / from
        return copy(amount = value.short() + amount.removePrefix(number.value))
    }

    private fun Double.short(): String {
        // Nobody weighs 133.3 g: big amounts go to whole numbers, small ones to a quarter.
        val rounded = if (this >= WHOLE_FROM) round(this)
        else maxOf(round(this * QUARTERS), 1.0) / QUARTERS
        val text = rounded.toString()
        return if (text.endsWith(".0")) text.dropLast(2) else text
    }

    companion object {
        const val MAX_NAME_LENGTH = 60
        const val MAX_AMOUNT_LENGTH = 40
        private const val WHOLE_FROM = 10
        private const val QUARTERS = 4
        private val LeadingNumber = Regex("""^\d+(?:[.,]\d+)?""")
    }
}
