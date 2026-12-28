package com.eyther.lumbridge.features.receipts.domain.model

/** Shops whose name is easier to recognise anywhere on the paper than to read off a logo. */
internal enum class KnownShopDomain(val title: String, val groceries: Boolean = true) {
    ALDI("Aldi"),
    AMANHECER("Amanhecer"),
    APOLONIA("Apolónia"),
    AUCHAN("Auchan"),
    CELEIRO("Celeiro"),
    CONTINENTE("Continente"),
    COVIRAN("Coviran"),
    FROIZ("Froiz"),
    INTERMARCHE("Intermarché"),
    LIDL("Lidl"),
    MERCADONA("Mercadona"),
    MEU_SUPER("Meu Super"),
    MINIPRECO("Minipreço"),
    PINGO_DOCE("Pingo Doce"),
    DECATHLON("Decathlon", groceries = false),
    EL_CORTE_INGLES("El Corte Inglés", groceries = false),
    FNAC("Fnac", groceries = false),
    IKEA("IKEA", groceries = false),
    LEROY_MERLIN("Leroy Merlin", groceries = false),
    PRIMARK("Primark", groceries = false),
    WORTEN("Worten", groceries = false);

    // Web addresses run the words together.
    private val letters = title.folded().replace(" ", " ?")
    private val pattern = Regex("""(?<![a-z])$letters(?![a-z])""")

    companion object {
        // A supermarket's own brand is printed among the items, so the top of the paper wins.
        private const val TOP_ROWS = 8

        // Streets are named after some of them: "Rua de Santa Apolonia".
        private val Street = Regex("""\b(rua|av|avenida|praca|largo|estrada|travessa)\b""")

        fun find(rows: List<String>): KnownShopDomain? =
            firstOn(rows = rows.take(TOP_ROWS)) ?: firstOn(rows = rows.drop(TOP_ROWS))

        private fun firstOn(rows: List<String>): KnownShopDomain? =
            rows.firstNotNullOfOrNull { row ->
                val text = row.folded().split(Street).first()
                entries.firstOrNull { it.pattern.containsMatchIn(text) }
            }
    }
}
