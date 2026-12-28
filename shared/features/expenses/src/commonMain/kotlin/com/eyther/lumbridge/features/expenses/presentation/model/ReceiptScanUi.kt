package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain

/**
 * What a receipt gives a new expense besides what it fills in.
 *
 * @param items What it seems to hold from the shopping lists.
 */
@Immutable
data class ReceiptScanUi(
    val reading: Boolean = false,
    val totalMissing: Boolean = false,
    val keepsPhoto: Boolean = true,
    val items: List<BoughtItemDomain> = emptyList(),
    val tickedIds: Set<String> = emptySet(),
) {
    // The list they are all on, or null when there are several.
    val listName: String? = items.map { it.listName }.distinct().singleOrNull()

    fun toggled(id: String): ReceiptScanUi =
        copy(
            tickedIds = if (id in tickedIds) tickedIds - id else tickedIds + id,
        )
}
