package com.eyther.lumbridge.features.shopping.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import kotlinx.coroutines.flow.MutableStateFlow

class ShoppingListOrderFixtureDataSource : ShoppingListOrderDataSource {
    private val order = MutableStateFlow<List<String>>(emptyList())

    override fun stream() = order

    override suspend fun save(ids: List<String>): AppResult<Unit> {
        order.value = ids
        return AppResult.Success(Unit)
    }
}
