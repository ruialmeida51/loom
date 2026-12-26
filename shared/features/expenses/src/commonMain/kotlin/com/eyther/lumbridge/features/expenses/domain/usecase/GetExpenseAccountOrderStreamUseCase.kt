package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import kotlinx.coroutines.flow.StateFlow

class GetExpenseAccountOrderStreamUseCase(
    private val expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
) {
    operator fun invoke(): StateFlow<List<String>> = expenseAccountOrderDataSource.stream()
}
