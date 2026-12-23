package com.eyther.lumbridge.features.dinner.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain

/**
 * What the home has to cook with: its shopping list, and what is in the cupboard already.
 *
 * @param added Put on the list a moment ago, until the list itself says so.
 * @param atHome Ingredients somebody ticked as already there tonight.
 */
data class KitchenDomain(
    val shopping: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
    val preferredListId: String = "",
    val added: Set<String> = emptySet(),
    val atHome: Set<String> = emptySet(),
) {
    val list: ShoppingListDomain? = shopping
        .resolveActiveListId(preferredId = preferredListId)
        .let { id -> shopping.activeLists.firstOrNull { it.id == id } }

    fun has(ingredient: IngredientDomain): Boolean = ingredient.key in atHome

    fun isOnList(ingredient: IngredientDomain): Boolean =
        list != null && (
            ingredient.key in added ||
                shopping.containsUncheckedItem(listId = list.id, name = ingredient.name.trim())
        )
}
