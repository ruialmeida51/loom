package com.eyther.lumbridge.features.receipts.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain

/**
 * Something on a shopping list that a receipt seems to hold.
 *
 * @param listName The list it is on.
 * @param printed The row of the receipt it was found on.
 * @param sure Whether the names agree well enough to tick it without asking.
 */
data class BoughtItemDomain(
    val item: ShoppingItemDomain,
    val listName: String,
    val printed: String,
    val sure: Boolean,
)
