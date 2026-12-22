package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.mapToResult
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The repeating expense an account records next, or null when none is active. */
class GetNextBillStreamUseCase(
    private val getActiveBillsStreamUseCase: GetActiveBillsStreamUseCase,
) {

    operator fun invoke(accountId: String): Flow<AppResult<RecurringExpenseDomain?>> =
        getActiveBillsStreamUseCase(accountId = accountId).map { result ->
            result.mapToResult { it.firstOrNull() }
        }
}
