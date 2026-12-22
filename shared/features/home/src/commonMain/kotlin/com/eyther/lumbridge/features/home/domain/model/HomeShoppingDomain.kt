package com.eyther.lumbridge.features.home.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain

/**
 * The selected shopping list and what is still to pick up on it.
 *
 * @param snapshot Every list and item, so ticking one keeps its nested family consistent.
 */
data class HomeShoppingDomain(
    val list: ShoppingListDomain?,
    val items: List<ShoppingItemDomain>,
    val snapshot: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
) {

    /** The rows to save when [item] goes in the basket, as they are now and as they become. */
    fun tick(item: ShoppingItemDomain): HomeShoppingTickDomain {
        val after = snapshot.changeGroup(item.copy(checked = true))
        val ids = after.map { it.id }.toSet()

        return HomeShoppingTickDomain(
            before = snapshot.items.filter { it.id in ids },
            after = after,
        )
    }

    fun withoutItems(ids: Set<String>): HomeShoppingDomain =
        copy(
            items = items.filterNot { it.id in ids },
        )
}
