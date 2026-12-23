package com.eyther.lumbridge.features.dinner.domain.model

import kotlin.math.round

/** @param amount In the cook's own words, such as "400 g" or "a handful". */
data class IngredientDomain(val name: String, val amount: String = "") {
    // Two spellings of one thing, so nothing is bought twice.
    val key: String = name.trim().lowercase()

    /** Scales the numbers an amount starts with; "a handful" stays a handful. */
    fun scaled(from: Int, to: Int): IngredientDomain {
        val start = LeadingAmount.find(amount)
        if (from == to || from < 1 || start == null) return this
        val scaled = AnyNumber.replace(start.value) { number ->
            (number.value.toAmount() * to / from).short()
        }
        return copy(amount = scaled + amount.removePrefix(start.value))
    }

    // "2", "1,5", "1/2" or "1 1/2".
    private fun String.toAmount(): Double =
        split(' ').sumOf { part ->
            val pieces = part.replace(',', '.').split('/').map { it.toDouble() }
            pieces.first() / pieces.getOrElse(1) { 1.0 }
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
        private const val ONE_NUMBER = """(?:\d+ )?[1-9]\d*/[1-9]\d*|\d+(?:[.,]\d+)?"""
        private val AnyNumber = Regex(ONE_NUMBER)

        // One number, or a range such as "2-3".
        private val LeadingAmount = Regex("""^(?:$ONE_NUMBER)(?:\s*[-–]\s*(?:$ONE_NUMBER))?""")
    }
}

/** The same thing asked for twice becomes one line with both amounts. */
fun List<IngredientDomain>.merged(): List<IngredientDomain> =
    groupBy { it.key }.values.map { same ->
        same.first().copy(
            amount = same
                .map { it.amount }
                .filter { it.isNotEmpty() }
                .joinToString(separator = " + ")
                .take(IngredientDomain.MAX_AMOUNT_LENGTH),
        )
    }
