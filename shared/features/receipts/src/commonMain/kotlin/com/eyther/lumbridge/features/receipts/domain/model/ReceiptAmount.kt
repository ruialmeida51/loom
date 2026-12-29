package com.eyther.lumbridge.features.receipts.domain.model

// "23,47", "1.234,50" or "23, 47": the phone often sees a gap after the comma. Not "6,00%".
private val Amount = Regex(
    """(?<![\d.,])(\d{1,3}(?:[ .]\d{3})+|\d{1,6}) ?[.,] ?(\d{2})(?![\d%]| ?%|[.,]\d)""",
)

/** The last sum of money printed on this row, which is the one in the price column. */
internal fun String.lastAmountMinor(): Long? =
    Amount.findAll(this).lastOrNull()?.let { match ->
        val (whole, cents) = match.destructured
        whole.filter { it.isDigit() }.toLong() * 100 + cents.toLong()
    }

internal fun String.withoutAmounts(): String = replace(Amount, " ")
