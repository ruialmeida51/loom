package com.eyther.lumbridge.features.home.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain

/**
 * What is still to pick up on the selected shopping list.
 *
 * @param started Whether any list holds an item, ticked ones included.
 */
data class HomeShoppingDomain(val items: List<ShoppingItemDomain>, val started: Boolean)
