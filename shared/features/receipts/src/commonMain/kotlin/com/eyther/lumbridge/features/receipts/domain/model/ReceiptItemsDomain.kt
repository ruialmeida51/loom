package com.eyther.lumbridge.features.receipts.domain.model

/** The rows of things bought: everything with a name above the total, if one is printed. */
internal object ReceiptItemsDomain {
    private const val FEWEST_LETTERS = 3

    // Tax codes and percentages around the name, as in "(A) PAO MISTURA 1,95 C 6%".
    private val Marks = Regex("""\d+([.,]\d+)? ?%|\([A-Za-z]\)|(^| )[A-Za-z*€](?= |$)""")
    private val Spaces = Regex("""\s+""")

    fun find(rows: List<String>, totalRow: Int?): List<String> =
        rows
            .take(totalRow ?: rows.size)
            .map { row ->
                row.withoutAmounts().replace(Marks, " ").replace(Spaces, " ").trim()
            }
            .filter { name -> name.count { it.isLetter() } >= FEWEST_LETTERS }
}
