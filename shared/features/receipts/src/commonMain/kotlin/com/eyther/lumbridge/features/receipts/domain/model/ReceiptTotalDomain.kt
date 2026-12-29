package com.eyther.lumbridge.features.receipts.domain.model

/** Finds what was paid, on receipts whose QR code can't be read. */
internal object ReceiptTotalDomain {
    // Surest first: a plain "total" may come before a discount. Phones often miss a space, as in
    // "TOTALA PAGAR", or take a letter for a digit.
    private val Labels = listOf(
        Regex(
            """\b(t[o0]ta[l1i] ?(a ?)?pagar|valor ?a ?pagar|t[o0]ta[l1i] ?pago|amount ?due""" +
                """|t[o0]ta[l1i] ?due)\b""",
        ),
        Regex("""\bt[o0]ta[l1i] ?(eur|euros?)?\b"""),
        Regex("""\b(multibanco|cartao|mb ?way|visa|mastercard)\b"""),
    )

    // Totals of something else: tax, what was saved, how many things, points on a card.
    private val OtherTotals = Regex(
        """sub ?-?total|\biva\b|\bvat\b|desconto|poupanc|poupou|artigo|\bitens\b|incidencia""" +
            """|liquido|\btaxa\b|saldo|pontos|acumulad|\bbase\b|troco""",
    )

    fun find(rows: List<String>): PrintedTotal? =
        Labels.firstNotNullOfOrNull { label ->
            rows.indices
                .filter { rows.isLabelled(index = it, label = label) }
                .mapNotNull { index ->
                    rows.amountAt(index = index)?.let { minorUnits ->
                        PrintedTotal(minorUnits = minorUnits, row = index)
                    }
                }
                .maxByOrNull { it.minorUnits }
        }

    private fun List<String>.isLabelled(index: Int, label: Regex): Boolean {
        val row = this[index].folded()
        return label.containsMatchIn(row) && !OtherTotals.containsMatchIn(row)
    }

    // A total in large print can end up on the row below its label.
    private fun List<String>.amountAt(index: Int): Long? =
        this[index].lastAmountMinor()
            ?: getOrNull(index + 1)?.let { next ->
                if (next.any { it.isLetter() }) null else next.lastAmountMinor()
            }

    /** @param row Where it is printed, which is where the things bought end. */
    data class PrintedTotal(val minorUnits: Long, val row: Int)
}
