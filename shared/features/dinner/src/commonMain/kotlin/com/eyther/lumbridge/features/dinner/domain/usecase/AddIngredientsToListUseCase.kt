package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase

class AddIngredientsToListUseCase(private val addShoppingItemsUseCase: AddShoppingItemsUseCase) {
    /** Keyed by the new items' ids, so trying again after a lost reply adds nothing twice. */
    suspend operator fun invoke(
        ingredientsByItemId: Map<String, IngredientDomain>,
        listId: String,
    ): AppResult<Unit> = safeCall {
        ingredientsByItemId
            .map { (id, ingredient) ->
                ShoppingItemDomain(
                    id = id,
                    name = ingredient.name,
                    quantity = ingredient.amount,
                    category = "Other",
                    checked = false,
                    listId = listId,
                )
            }
            .chunked(ITEMS_AT_ONCE)
            .forEach { addShoppingItemsUseCase(it).getOrThrow() }
    }

    private companion object {
        // The server takes at most this many shopping items at a time.
        const val ITEMS_AT_ONCE = 50
    }
}
