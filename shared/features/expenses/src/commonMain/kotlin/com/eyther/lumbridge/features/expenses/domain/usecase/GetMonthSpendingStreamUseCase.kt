package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

/** What the selected account spent in the calendar month of a day; follows the selection. */
@OptIn(ExperimentalCoroutinesApi::class)
class GetMonthSpendingStreamUseCase(
    private val expenseDataSource: ExpenseDataSource,
    private val getSelectedExpenseAccountStreamUseCase: GetSelectedExpenseAccountStreamUseCase,
) {
    operator fun invoke(month: LocalDate): Flow<AppResult<MonthSpendingDomain>> =
        getSelectedExpenseAccountStreamUseCase().flatMapLatest { result ->
            when (result) {
                is AppResult.Failure -> flowOf(result)
                is AppResult.Success ->
                    expenseDataSource.streamMonthSpending(
                        accountId = result.value.id,
                        month = month,
                    )
            }
        }
}
