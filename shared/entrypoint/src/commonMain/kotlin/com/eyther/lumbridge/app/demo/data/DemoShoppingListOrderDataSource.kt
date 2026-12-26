package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DemoShoppingListOrderDataSource(
    private val store: DemoHouseholdStore,
) : ShoppingListOrderDataSource {
    override fun stream(): StateFlow<List<String>> = store.shoppingListOrder.asStateFlow()

    override suspend fun save(ids: List<String>): AppResult<Unit> {
        store.shoppingListOrder.value = ids
        return AppResult.Success(Unit)
    }
}
