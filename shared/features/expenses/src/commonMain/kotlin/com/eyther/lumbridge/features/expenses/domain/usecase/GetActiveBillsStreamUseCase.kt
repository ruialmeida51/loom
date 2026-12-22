package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.mapToResult
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseStatusDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The repeating expenses an account still records, soonest first. */
class GetActiveBillsStreamUseCase(
    private val recurringExpenseDataSource: RecurringExpenseDataSource,
) {

    operator fun invoke(accountId: String): Flow<AppResult<List<RecurringExpenseDomain>>> =
        recurringExpenseDataSource.stream(accountId = accountId).map { result ->
            result.mapToResult { rules ->
                rules
                    .filter { it.status == RecurringExpenseStatusDomain.ACTIVE }
                    .sortedWith(compareBy({ it.nextOn }, { it.id }))
            }
        }
}
