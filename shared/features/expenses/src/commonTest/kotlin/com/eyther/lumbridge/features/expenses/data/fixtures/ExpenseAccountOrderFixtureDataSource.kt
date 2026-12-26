package com.eyther.lumbridge.features.expenses.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import kotlinx.coroutines.flow.MutableStateFlow

class ExpenseAccountOrderFixtureDataSource : ExpenseAccountOrderDataSource {
    private val order = MutableStateFlow<List<String>>(emptyList())

    override fun stream() = order

    override suspend fun save(ids: List<String>): AppResult<Unit> {
        order.value = ids
        return AppResult.Success(Unit)
    }
}
