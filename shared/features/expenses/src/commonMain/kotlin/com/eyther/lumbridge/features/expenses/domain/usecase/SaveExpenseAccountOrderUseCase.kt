package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource

class SaveExpenseAccountOrderUseCase(
    private val expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
) {
    suspend operator fun invoke(ids: List<String>): AppResult<Unit> =
        expenseAccountOrderDataSource.save(ids = ids)
}
