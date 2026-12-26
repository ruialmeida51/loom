package com.eyther.lumbridge.features.shopping.data.local.datasource

import com.eyther.lumbridge.core.data.local.DeviceOrderStorage
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.flow.StateFlow

class CommonShoppingListOrderDataSource(
    context: HouseholdContextDomain,
) : ShoppingListOrderDataSource {
    private val storage = DeviceOrderStorage(
        key = "shopping-list-order-${context.userId}-${context.id}",
    )

    override fun stream(): StateFlow<List<String>> = storage.stream()

    override suspend fun save(ids: List<String>): AppResult<Unit> = safeApiCall {
        storage.put(ids = ids)
    }
}
