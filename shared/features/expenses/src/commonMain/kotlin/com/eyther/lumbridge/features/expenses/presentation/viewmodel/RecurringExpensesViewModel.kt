package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpensesStreamUseCase
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesState
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.household.presentation.mapper.toHouseholdTextResource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

private const val TAG = "RecurringExpensesViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class RecurringExpensesViewModel(
    private val getRecurringExpensesStreamUseCase: GetRecurringExpensesStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : RecurringExpensesViewModelContract() {

    private val refreshRequests = MutableStateFlow(0)
    private val shownAccountId = MutableStateFlow<String?>(null)

    private val mutableState = MutableStateFlow(RecurringExpensesState(userId = context.userId))
        .observeWith(viewModelScope) { state ->
            combine(shownAccountId.filterNotNull(), refreshRequests, ::Pair)
                .flatMapLatest { (accountId, requestVersion) ->
                    getRecurringExpensesStreamUseCase(accountId = accountId)
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                        .filter { requestVersion == refreshRequests.value }
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadFailed = false,
                                bills = result.value.sortedWith(
                                    // A paused one has no next day yet, so it waits below.
                                    compareBy<RecurringExpenseDomain> { it.cancelled }
                                        .thenBy { !it.active }
                                        .thenBy { it.nextOn },
                                ),
                                loadError = null,
                            )

                        is AppResult.Failure ->
                            copy(
                                loadError = result.error.toExpensesTextResource(),
                                loadFailed = true,
                                loading = false,
                                refreshing = false,
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            getMembersStreamUseCase(householdId = context.id, includeInactive = true)
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                role = result.value.firstOrNull { it.id == context.userId }?.role,
                                payerNames = result.value.associate { it.id to it.name },
                            )
                        is AppResult.Failure ->
                            copy(
                                error = result.error.toHouseholdTextResource(),
                            )
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onPageShown(account: ExpenseAccountDomain?, section: MoneySectionUi) {
        logManager.debug(TAG, "📝 onPageShown(account(${account?.id}), section($section))")

        mutableState.update { oldState ->
            val shown = oldState.copy(
                account = account,
                isOpen = section == MoneySectionUi.BILLS,
            )
            if (account?.id == oldState.account?.id) shown else shown.withoutBills()
        }
        shownAccountId.value = account?.id
    }

    // Another account starts with nothing, neither the bills nor the troubles of the one before.
    private fun RecurringExpensesState.withoutBills(): RecurringExpensesState =
        copy(
            bills = emptyList(),
            loading = true,
            refreshing = false,
            loadFailed = false,
            loadError = null,
            error = null,
        )

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        clearError()
    }

    private fun clearError() {
        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
            )
        }
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        if (state.value.loading || state.value.refreshing) return
        refreshRequests.update { oldVersion -> oldVersion + 1 }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        // Money asks both its lists; one not open, or without an account yet, has nothing to load.
        if (state.value.refreshing || !state.value.isOpen || state.value.account == null) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
            )
        }
        clearError()
        refreshRequests.update { oldVersion -> oldVersion + 1 }
    }
}
