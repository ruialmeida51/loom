package com.eyther.lumbridge.features.receipts.domain.model

import kotlinx.datetime.LocalDate

/**
 * What a receipt says. Whatever could not be found is null.
 *
 * @param items The rows of things bought, as printed, without their prices.
 * @param groceries It comes from a supermarket.
 */
data class ReceiptDomain(
    val totalMinor: Long? = null,
    val day: LocalDate? = null,
    val shop: String? = null,
    val groceries: Boolean = false,
    val items: List<String> = emptyList(),
) {
    companion object {
        /** The code is exact where there is one, so the printed text only fills in the rest. */
        fun from(print: ReceiptPrintDomain, today: LocalDate): ReceiptDomain {
            val rows = print.rows()
            val code = print.codes.firstNotNullOfOrNull { FiscalCodeDomain.parse(text = it) }
            val known = KnownShopDomain.find(rows = rows)
            return ReceiptDomain(
                totalMinor = (code?.totalMinor ?: ReceiptTotalDomain.find(rows = rows))
                    ?.let { total -> if (total > 0) total else null },
                day = code?.day?.let { day -> if (day <= today) day else null }
                    ?: ReceiptDayDomain.find(rows = rows, today = today),
                shop = known?.title ?: ReceiptShopDomain.find(rows = rows),
                groceries = known?.groceries == true,
                items = ReceiptItemsDomain.find(rows = rows),
            )
        }
    }
}
