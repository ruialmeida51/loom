package com.eyther.lumbridge.features.dinner.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain

/**
 * What the home has to cook with: its shopping list, and what is in the cupboard already.
 *
 * @param added Put on the list a moment ago, until the list itself says so.
 * @param choices What was ticked as already there, and how many each meal is for.
 * @param people How many live here, or 0 while that is not known.
 */
data class KitchenDomain(
    val shopping: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
    val preferredListId: String = "",
    val added: Set<String> = emptySet(),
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

    fun isOnList(ingredient: IngredientDomain): Boolean =
        list != null && (
            ingredient.key in added ||
                shopping.containsUncheckedItem(listId = list.id, name = ingredient.name.trim())
        )
}
