package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain

/**
 * What a receipt gives a new expense besides what it fills in.
 *
 * @param notice Why the total is still to be typed in.
 * @param items What it seems to hold from the shopping lists.
 * @param listsUnread The lists could not be loaded, which is not the same as holding none of it.
 */
@Immutable
data class ReceiptScanUi(
    val notice: TextResource? = null,
    val keepsPhoto: Boolean = true,
    val items: List<BoughtItemDomain> = emptyList(),
    val tickedIds: Set<String> = emptySet(),
    val listsUnread: Boolean = false,
) {
    // The list they are all on, or null when there are several.
    val listName: String? = items.map { it.listName }.distinct().singleOrNull()

    // What is lost with the photo when Android closes the app: itself, or what it ticks.
    val needsPhoto: Boolean = keepsPhoto || items.isNotEmpty()

    fun toggled(id: String): ReceiptScanUi =
        copy(
            tickedIds = if (id in tickedIds) tickedIds - id else tickedIds + id,
        )
}
