package com.eyther.lumbridge.features.receipts.domain.model

/** Reads the shop's name off the top of the paper, for shops that aren't well known. */
internal object ReceiptShopDomain {
    private const val TOP_ROWS = 5
    private const val FEWEST_LETTERS = 3
    private const val MOST_LETTERS = 40
    private const val MOSTLY_LETTERS = 0.7
    private val SmallWords = setOf("a", "as", "com", "d", "da", "das", "de", "do", "dos", "e", "o")

    // Company forms after the name, as in "Padaria Central, Lda."
    private val CompanyForm = Regex(
        """[\s,.-]*\b(unipessoal|s\.? ?a|lda|sociedade unipessoal|ltd|s\.? ?l)\b\.?.*$""",
        RegexOption.IGNORE_CASE,
    )
    private val NotAName = Regex(
        """\b(fatura|factura|recibo|talao|nif|nipc|contribuinte|contrib|tel|telef|telefone""" +
            """|rua|av|avenida|praca|largo|estrada|travessa|original|duplicado|segunda via""" +
            """|data|hora|cliente|consumidor|mesa|caixa|operador|capital|matricula|bem vindo""" +
            """|obrigado|receipt|invoice|welcome|date|table)\b|www|\.pt|\.com|@""",
    )

    fun find(rows: List<String>): PrintedShop? =
        rows
            .take(TOP_ROWS)
            .mapIndexed { index, text ->
                val name = text.replace(CompanyForm, "").trim(' ', ',', '.', '-', '*', '"')
                PrintedShop(name = name, row = index)
            }
            .firstOrNull { it.name.isName() }
            ?.let { shop -> shop.copy(name = shop.name.readable()) }

    private fun String.isName(): Boolean {
        val letters = count { it.isLetter() }
        return letters in FEWEST_LETTERS..MOST_LETTERS &&
            letters >= count { !it.isWhitespace() } * MOSTLY_LETTERS &&
            // Something with a price is what was bought.
            lastAmountMinor() == null &&
            !NotAName.containsMatchIn(folded())
    }

    /** Receipts shout. Names already in small letters stay as they are. */
    private fun String.readable(): String {
        val words = split(' ').filter { it.isNotEmpty() }
        if (any { it.isLowerCase() }) return words.joinToString(separator = " ")
        return words
            .mapIndexed { index, word ->
                val small = word.lowercase()
                if (index > 0 && small in SmallWords) small
                else small.replaceFirstChar { it.uppercase() }
            }
            .joinToString(separator = " ")
    }

    data class PrintedShop(val name: String, val row: Int)
}
