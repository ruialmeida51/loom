package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsActionDomain
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsEventDomain
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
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
    private val controlRecurringExpenseUseCase: ControlRecurringExpenseUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val deleteRecurringExpenseUseCase: DeleteRecurringExpenseUseCase,
    private val context: HouseholdContextDomain,
    private val trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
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
                        .filter { requestVersion == refreshRequests.value && !state.value.busy }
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
            deletion = null,
            loading = true,
            refreshing = false,
            loadFailed = false,
            loadError = null,
            error = null,
        )

    override fun onControlSchedule(
        bill: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) {
        logManager.debug(TAG, "📝 onControlSchedule(bill(${bill.id}), action($action))")

        if (state.value.busy) return

        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }

        launch {
            val result = controlRecurringExpenseUseCase(rule = bill, action = action)
            if (result is AppResult.Success) {
                trackAnalyticsEventUseCase(
                    event = AnalyticsEventDomain.ActionCompleted(
                        action = AnalyticsActionDomain.RECURRING_EXPENSE_UPDATED,
                    ),
                )
            }

            refreshRequests.update { oldVersion -> oldVersion + 1 }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            deletion = null,
                            bills = oldState.bills.map { schedule ->
                                if (schedule.id == bill.id) result.value else schedule
                            },
                        )

                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            deletion = null,
                            error = result.error.toExpensesTextResource(),
                        )
                }
            }
        }
    }

    override fun onDeleteRequested(bill: RecurringExpenseDomain) {
        logManager.debug(TAG, "📝 onDeleteRequested(bill(${bill.id}))")

        if (
            state.value.busy ||
                !bill.canDelete(userId = context.userId, isOwner = state.value.isOwner)
        )
            return
        mutableState.update { oldState ->
            oldState.copy(
                deletion = bill,
            )
        }
    }

    override fun onDeleteDismissed() {
        logManager.debug(TAG, "📝 onDeleteDismissed()")

        if (!state.value.busy) mutableState.update { oldState ->
            oldState.copy(
                deletion = null,
            )
        }
    }

    override fun onDeleteConfirmed() {
        logManager.debug(TAG, "📝 onDeleteConfirmed()")

        val bill = state.value.deletion ?: return
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = deleteRecurringExpenseUseCase(rule = bill)
            refreshRequests.update { oldVersion -> oldVersion + 1 }
            when (result) {
                is AppResult.Success ->
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            deletion = null,
                            bills = oldState.bills.filterNot { it.id == bill.id },
                        )
                    }
                is AppResult.Failure ->
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            error = result.error.toExpensesTextResource(),
                        )
                    }
            }
        }
    }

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

        if (state.value.loading || state.value.refreshing || state.value.busy) return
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
