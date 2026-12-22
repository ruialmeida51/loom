package com.eyther.lumbridge.features.home.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain

/** One tick on Home: the item and any nested family it changes, before and after. */
data class HomeShoppingTickDomain(
    val before: List<ShoppingItemDomain>,
    val after: List<ShoppingItemDomain>,
) {

    /** What to save to take the tick back, on top of the versions the server [saved]. */
    fun undo(saved: List<ShoppingItemDomain>): List<ShoppingItemDomain> {
        val versions = saved.associate { it.id to it.version }

        return before.map { item -> item.copy(version = versions[item.id] ?: item.version) }
    }
}
