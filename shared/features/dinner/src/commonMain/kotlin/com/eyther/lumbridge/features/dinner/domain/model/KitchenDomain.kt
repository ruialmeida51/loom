package com.eyther.lumbridge.features.dinner.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain

/**
 * What the home has to cook with: its shopping list, and what is in the cupboard already.
 *
 * @param added Put on the list a moment ago, by item id, until the list itself has that item.
 * @param choices What was ticked as already there, and how many each meal is for.
 * @param people How many live here, or 0 while that is not known.
 */
data class KitchenDomain(
    val shopping: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
    val preferredListId: String = "",
    val added: Map<String, IngredientDomain> = emptyMap(),
    val choices: KitchenChoicesDomain = KitchenChoicesDomain(),
    val people: Int = 0,
) {
    val list: ShoppingListDomain? = shopping
        .resolveActiveListId(preferredId = preferredListId)
        .let { id -> shopping.activeLists.firstOrNull { it.id == id } }

    fun isAtHome(ingredient: IngredientDomain): Boolean = ingredient.key in choices.atHome

    /** As chosen for this meal, else one each. */
    fun servingsOf(meal: MealDomain): Int =
        choices.servings[meal.key] ?: if (people == 0) meal.serves else people

    /** What a [loaded] list was read too early to hold still counts as on it. */
    fun withShopping(loaded: ShoppingSnapshotDomain): KitchenDomain {
        val known = (loaded.items + loaded.history).map { it.id }.toSet()
        return copy(
            shopping = loaded,
            added = added - known,
        )
    }

    fun isOnList(ingredient: IngredientDomain): Boolean =
        list != null && (
            added.values.any { it.key == ingredient.key } ||
                shopping.containsUncheckedItem(listId = list.id, name = ingredient.name.trim())
        )
}
