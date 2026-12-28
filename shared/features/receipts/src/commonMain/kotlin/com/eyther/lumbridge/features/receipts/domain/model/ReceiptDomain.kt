package com.eyther.lumbridge.features.receipts.domain.model

import kotlinx.datetime.LocalDate

/**
 * What a receipt says. Whatever could not be found is null.
 *
 * @param itemRows The rows of things bought, as printed, without their prices.
 * @param groceries It comes from a supermarket.
 */
data class ReceiptDomain(
    val totalMinor: Long? = null,
    val day: LocalDate? = null,
    val shop: String? = null,
    val groceries: Boolean = false,
    val itemRows: List<String> = emptyList(),
) {
    companion object {
        /** The code is exact where there is one, so the printed text only fills in the rest. */
        fun from(print: ReceiptPrintDomain, today: LocalDate): ReceiptDomain {
            val rows = print.rows()
            val code = print.codes.firstNotNullOfOrNull { FiscalCodeDomain.parse(text = it) }
            val known = KnownShopDomain.find(rows = rows)
            val printed = ReceiptTotalDomain.find(rows = rows)
            // Money given back is not an expense, and what came back is still to buy.
            val refund = code?.refund == true
            val total = if (refund) 0 else code?.totalMinor ?: printed?.minorUnits ?: 0
            val codeDay = code?.day
            return ReceiptDomain(
                totalMinor = if (total > 0) total else null,
                day = if (codeDay == null || codeDay > today) {
                    ReceiptDayDomain.find(rows = rows, today = today)
                } else {
                    codeDay
                },
                shop = known?.title ?: ReceiptShopDomain.find(rows = rows),
                groceries = known?.groceries == true,
                itemRows = if (refund) {
                    emptyList()
                } else {
                    ReceiptItemsDomain.find(rows = rows, totalRow = printed?.row)
                },
            )
        }
    }
}
