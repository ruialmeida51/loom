package com.eyther.lumbridge.features.shopping.domain.usecase

import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import kotlinx.coroutines.flow.StateFlow

class GetShoppingListOrderStreamUseCase(
    private val shoppingListOrderDataSource: ShoppingListOrderDataSource,
) {
    operator fun invoke(): StateFlow<List<String>> = shoppingListOrderDataSource.stream()
}
