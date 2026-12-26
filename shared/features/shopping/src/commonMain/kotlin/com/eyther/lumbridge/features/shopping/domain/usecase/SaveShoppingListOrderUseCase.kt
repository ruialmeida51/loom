package com.eyther.lumbridge.features.shopping.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource

class SaveShoppingListOrderUseCase(
    private val shoppingListOrderDataSource: ShoppingListOrderDataSource,
) {
    suspend operator fun invoke(ids: List<String>): AppResult<Unit> =
        shoppingListOrderDataSource.save(ids = ids)
}
