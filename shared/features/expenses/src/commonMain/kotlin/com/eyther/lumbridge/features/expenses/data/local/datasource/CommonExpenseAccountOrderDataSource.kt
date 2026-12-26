package com.eyther.lumbridge.features.expenses.data.local.datasource

import com.eyther.lumbridge.core.data.local.DeviceOrderStorage
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.flow.StateFlow

class CommonExpenseAccountOrderDataSource(
    context: HouseholdContextDomain,
) : ExpenseAccountOrderDataSource {
    private val storage = DeviceOrderStorage(
        key = "expense-account-order-${context.userId}-${context.id}",
    )

    override fun stream(): StateFlow<List<String>> = storage.stream()

    override suspend fun save(ids: List<String>): AppResult<Unit> = safeApiCall {
        storage.put(ids = ids)
    }
}
