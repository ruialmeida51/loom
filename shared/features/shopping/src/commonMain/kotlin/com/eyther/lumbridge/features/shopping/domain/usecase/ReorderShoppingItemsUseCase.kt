package com.eyther.lumbridge.features.shopping.domain.usecase

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.errors.ShoppingError
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain

class ReorderShoppingItemsUseCase(private val shoppingDataSource: ShoppingDataSource) {

    suspend operator fun invoke(
        listId: String,
        itemIds: List<String>,
    ): AppResult<List<ShoppingItemDomain>> = safeCall {
        requireDomain(itemIds.isNotEmpty() && itemIds.distinct().size == itemIds.size) {
            ShoppingError.InvalidBatchSize()
        }
        shoppingDataSource.reorderItems(listId = listId, itemIds = itemIds).getOrThrow()
    }
}
