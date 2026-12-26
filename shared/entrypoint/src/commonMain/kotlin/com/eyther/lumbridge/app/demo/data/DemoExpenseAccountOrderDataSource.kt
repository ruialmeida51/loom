package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DemoExpenseAccountOrderDataSource(
    private val store: DemoHouseholdStore,
) : ExpenseAccountOrderDataSource {
    override fun stream(): StateFlow<List<String>> = store.expenseAccountOrder.asStateFlow()

    override suspend fun save(ids: List<String>): AppResult<Unit> {
        store.expenseAccountOrder.value = ids
        return AppResult.Success(Unit)
    }
}
