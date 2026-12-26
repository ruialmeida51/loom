package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ACTION_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountLedgerStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountSpendingUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountOrderStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMonthSpendingStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RecordSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountOrderUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SelectExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.detail_deleted
import com.eyther.lumbridge.features.expenses.generated.resources.payment_deleted
import com.eyther.lumbridge.features.expenses.generated.resources.payment_saved
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.model.BalanceShareRequestUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostState
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.household.presentation.mapper.toHouseholdTextResource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

private const val TAG = "BalancesHostViewModel"

/**
 * The chosen account and its ledger, which the overview, Settle up and Balances show together. One
 * ledger behind all three means opening one of them loads nothing again, and a repayment that has
 * to be tried again keeps its id wherever that happens.
 *
 * It also archives and deletes accounts. That and recording a repayment share one busy lock, so
 * neither starts, and nobody changes account, while the other is being saved.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BalancesHostViewModel(
    private val getAccountLedgerStreamUseCase: GetAccountLedgerStreamUseCase,
    private val getExpenseAccountsStreamUseCase: GetExpenseAccountsStreamUseCase,
    private val getExpenseAccountOrderStreamUseCase: GetExpenseAccountOrderStreamUseCase,
    private val saveExpenseAccountOrderUseCase: SaveExpenseAccountOrderUseCase,
    private val selectExpenseAccountUseCase: SelectExpenseAccountUseCase,
    private val saveExpenseAccountUseCase: SaveExpenseAccountUseCase,
    private val deleteExpenseAccountUseCase: DeleteExpenseAccountUseCase,
    private val removeSettlementUseCase: RemoveSettlementUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getPaymentHandlesUseCase: GetPaymentHandlesUseCase,
    private val getAccountSpendingUseCase: GetAccountSpendingUseCase,
    private val getMonthSpendingStreamUseCase: GetMonthSpendingStreamUseCase,
    private val getSettlementUseCase: GetSettlementUseCase,
    private val recordSettlementUseCase: RecordSettlementUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : BalancesHostViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val loadMoreRequests = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    private var successJob: Job? = null
    private var requestedAccountJob: Job? = null

    // Every repayment whose saving failed, though the server may have it: only its answer was lost.
    // Trying the same one again sends the same id, so the money cannot be recorded twice.
    private var unconfirmedPayments: List<SettlementDomain> = emptyList()
    private val mutableState = MutableStateFlow(
        BalancesHostState(
            userId = context.userId,
            timeZone = context.timeZone,
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getAccountLedgerStreamUseCase(
                            loadMoreRequests = loadMoreRequests,
                            // Reloading keeps the pages already scrolled through.
                            initialSize = maxOf(
                                LedgerPageDomain.PAGE_SIZE,
                                state.value.expenses.size + state.value.settlements.size,
                            ),
                        )
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .onEach { result ->
                    // One the ledger lists was saved after all: an equal debt later is new.
                    val listed = result.getOrNull()?.history?.settlements.orEmpty().map { it.id }
                    unconfirmedPayments = unconfirmedPayments.filterNot { it.id in listed }
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            account = result.value.account,
                            expenses = result.value.history.expenses,
                            settlements = result.value.history.settlements,
                            balances = result.value.balances,
                            hasMoreHistory = result.value.history.nextCursor != null,
                            loadingMoreHistory = result.value.loadingMore,
                            loadMoreHistoryError = result.value.loadMoreError
                                ?.toExpensesTextResource(),
                            loading = false,
                            refreshing = false,
                            loadError = null,
                        )
                        is AppResult.Failure -> copy(
                            loading = false,
                            refreshing = false,
                            loadingMoreHistory = false,
                            loadMoreHistoryError = null,
                            loadError = result.error.toExpensesTextResource(),
                        )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            getExpenseAccountOrderStreamUseCase().updateState(state) { ids ->
                copy(
                    accountOrder = ids,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getExpenseAccountsStreamUseCase() }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            accounts = result.value,
                        )
                        is AppResult.Failure ->
                            copy(
                                error = result.error.toExpensesTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getMembersStreamUseCase(householdId = context.id, includeInactive = true)
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success -> copy(
                            members = result.value,
                        )
                        is AppResult.Failure ->
                            copy(
                                error = result.error.toHouseholdTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            // A line on the balances screen; failing to load it leaves what was there, quietly.
            refreshRequests
                .flatMapLatest {
                    val today = today(context.timeZone)
                    getMonthSpendingStreamUseCase(month = today).map { result -> today to result }
                }
                .updateState(state) { (today, result) ->
                    when (result) {
                        is AppResult.Success -> copy(
                            today = today,
                            monthSpending = result.value,
                        )
                        // The history still needs to know which day is today.
                        is AppResult.Failure -> onDay(today)
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    init {
        launch { loadOwnPaymentHandles() }
    }

    override fun onShareBalances() {
        logManager.debug(TAG, "📝 onShareBalances()")

        val account = state.value.account ?: return
        if (state.value.preparingShare || state.value.shareRequest != null) return
        // Everyday has no end, so only other accounts (trips and the like) get a summary.
        if (account.isDefault) {
            mutableState.update { oldState ->
                oldState.copy(
                    shareRequest = BalanceShareRequestUi(),
                )
            }
            return
        }
        mutableState.update { oldState ->
            oldState.copy(
                preparingShare = true,
            )
        }
        launch {
            // The summary is a bonus: without it the balances are still worth sending.
            val spending = getAccountSpendingUseCase(accountId = account.id).getOrNull()
            mutableState.update { oldState ->
                oldState.copy(
                    preparingShare = false,
                    shareRequest = BalanceShareRequestUi(spending = spending),
                )
            }
        }
    }

    override fun onShareHandled() {
        logManager.debug(TAG, "📝 onShareHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                shareRequest = null,
            )
        }
    }

    private suspend fun loadOwnPaymentHandles() {
        // Optional: shared balances simply leave out how to pay you when this fails.
        val result = getPaymentHandlesUseCase(userIds = listOf(context.userId))
        if (result is AppResult.Success)
            mutableState.update { oldState ->
                oldState.copy(
                    ownPaymentHandles = result.value.firstOrNull(),
                )
            }
    }

    override fun onAccountSelected(id: String) {
        logManager.debug(TAG, "📝 onAccountSelected(id($id))")

        if (state.value.busy || state.value.account?.id == id) return
        mutableState.update { oldState ->
            oldState.copy(
                error = null,
            )
        }
        selectAccount(id = id)
    }

    override fun onAccountRequested(id: String) {
        logManager.debug(TAG, "📝 onAccountRequested(id($id))")

        requestedAccountJob?.cancel()
        if (!state.value.busy) {
            onAccountSelected(id)
            return
        }
        requestedAccountJob = launch {
            state.first { !it.busy }
            // Why the write failed, if it did, still shows over the account asked for.
            if (state.value.account?.id != id) selectAccount(id = id)
        }
    }

    private fun selectAccount(id: String) {
        mutableState.update { oldState ->
            oldState.copy(
                account = oldState.accounts.firstOrNull { it.id == id },
                expenses = emptyList(),
                settlements = emptyList(),
                balances = emptyMap(),
                monthSpending = null,
                hasMoreHistory = false,
                loadingMoreHistory = false,
                loadMoreHistoryError = null,
                loading = true,
            )
        }
        launch {
            when (val result = selectExpenseAccountUseCase(id = id)) {
                is AppResult.Success -> {
                    // Selecting the cached ID must also restart a stream that previously failed.
                    onContentChanged()
                }
                is AppResult.Failure ->
                    mutableState.update { oldState ->
                        oldState.copy(
                            loading = false,
                            refreshing = false,
                            error = result.error.toExpensesTextResource(),
                        )
                    }
            }
        }
    }

    override fun onDeleteAccountRequested(account: ExpenseAccountDomain) {
        logManager.debug(TAG, "📝 onDeleteAccountRequested(account(${account.id}))")

        if (
            state.value.busy ||
                !account.canManage(userId = context.userId, isOwner = state.value.isOwner)
        )
            return
        mutableState.update { oldState ->
            oldState.copy(
                deletingAccount = account,
                error = null,
            )
        }
    }

    override fun onCancelDeleteAccount() {
        logManager.debug(TAG, "📝 onCancelDeleteAccount()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deletingAccount = null,
            )
        }
    }

    override fun onConfirmDeleteAccount() {
        logManager.debug(TAG, "📝 onConfirmDeleteAccount()")

        val account = state.value.deletingAccount ?: return
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            when (val result = deleteExpenseAccountUseCase(account = account)) {
                is AppResult.Success -> {
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            deletingAccount = null,
                            accounts = oldState.accounts.filterNot { it.id == account.id },
                            monthSpending = if (oldState.account?.id == account.id) {
                                null
                            } else {
                                oldState.monthSpending
                            },
                        )
                    }
                    onContentChanged()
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

    override fun onReorderAccounts(ids: List<String>) {
        logManager.debug(TAG, "📝 onReorderAccounts(accounts(${ids.size}))")

        launch {
            val result = saveExpenseAccountOrderUseCase(ids = ids)
            if (result is AppResult.Failure)
                mutableState.update { oldState ->
                    oldState.copy(
                        error = result.error.toExpensesTextResource(),
                    )
                }
        }
    }

    override fun onArchiveAccount(account: ExpenseAccountDomain) {
        logManager.debug(TAG, "📝 onArchiveAccount(account(${account.id}))")

        if (
            state.value.busy ||
                !account.canManage(userId = context.userId, isOwner = state.value.isOwner)
        )
            return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = saveExpenseAccountUseCase(
                account = account.copy(archived = !account.archived),
            )
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                    error = result.errorOrNull()?.toExpensesTextResource(),
                )
            }
        }
    }

    override fun onExpenseDeleted() {
        logManager.debug(TAG, "📝 onExpenseDeleted()")

        showSuccess(message = TextResource.Resource(Res.string.detail_deleted))
        onContentChanged()
    }

    override fun onPaymentDeleted() {
        logManager.debug(TAG, "📝 onPaymentDeleted()")

        showSuccess(message = TextResource.Resource(Res.string.payment_deleted))
        onContentChanged()
    }

    override fun onSettle(suggestion: SuggestedSettlementDomain) {
        logManager.debug(TAG, "📝 onSettle()")

        val account = state.value.account ?: return
        if (state.value.busy || state.value.loading) return
        val payment = paymentFor(suggestion = suggestion, accountId = account.id)
        val balancesBefore = state.value.balances
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                settling = suggestion,
                error = null,
            )
        }
        launch {
            when (val result = recordSettlementUseCase(settlement = payment)) {
                is AppResult.Success -> {
                    unconfirmedPayments -= payment
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            settling = null,
                            // Shown as settled at once, so the same card cannot be used twice. The
                            // reload after the write may already have counted it.
                            balances = if (oldState.balances == balancesBefore) {
                                HouseholdLedgerDomain.balancesAfter(
                                    balances = balancesBefore,
                                    settlement = payment,
                                )
                            } else {
                                oldState.balances
                            },
                        )
                    }
                    showSuccess(
                        message = TextResource.Resource(Res.string.payment_saved),
                        undoPayment = payment,
                    )
                    // Starts the ledger again. An open one may pair the new history with the old
                    // balances for a moment, which would offer the settled debt a second time.
                    refreshRequests.update { oldVersion -> oldVersion + 1 }
                }
                is AppResult.Failure -> {
                    val listed = state.value.settlements.any { it.id == payment.id }
                    if (!listed && payment !in unconfirmedPayments) unconfirmedPayments += payment
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            settling = null,
                            error = result.error.toExpensesTextResource(),
                        )
                    }
                }
            }
        }
    }

    override fun onUndoSettle() {
        logManager.debug(TAG, "📝 onUndoSettle()")

        val payment = state.value.undoPayment ?: return
        if (state.value.busy) return
        successJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = safeCall {
                val saved = getSettlementUseCase(
                    id = payment.id,
                    accountId = payment.accountId,
                )
                    .getOrThrow()
                removeSettlementUseCase(settlement = saved).getOrThrow()
            }
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                    undoPayment = null,
                    successMessage = null,
                    error = result.errorOrNull()?.toExpensesTextResource(),
                )
            }
            if (result is AppResult.Success)
                showSuccess(message = TextResource.Resource(Res.string.payment_deleted))
            onContentChanged()
        }
    }

    override fun onDismissFeedback() {
        logManager.debug(TAG, "📝 onDismissFeedback()")

        if (state.value.busy) return
        successJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = null,
                undoPayment = null,
            )
        }
    }

    private fun paymentFor(
        suggestion: SuggestedSettlementDomain,
        accountId: String,
    ): SettlementDomain {
        return unconfirmedPayments.firstOrNull { payment ->
            payment.accountId == accountId &&
                payment.from == suggestion.from &&
                payment.to == suggestion.to &&
                payment.amountMinor == suggestion.amountMinor
        }
            ?: SettlementDomain(
                id = newId(),
                from = suggestion.from,
                to = suggestion.to,
                amountMinor = suggestion.amountMinor,
                occurredOn = today(context.timeZone),
                accountId = accountId,
                createdBy = context.userId,
            )
    }

    /** @param undoPayment Offers to take this repayment back while the message shows. */
    private fun showSuccess(message: TextResource, undoPayment: SettlementDomain? = null) {
        successJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = message,
                undoPayment = undoPayment,
            )
        }
        successJob = launch {
            delay(
                if (undoPayment == null) DEFAULT_ALERT_DURATION else DEFAULT_ACTION_ALERT_DURATION,
            )
            mutableState.update { oldState ->
                oldState.copy(
                    successMessage = null,
                    undoPayment = null,
                )
            }
        }
    }

    override fun onLoadMoreHistory() {
        logManager.debug(TAG, "📝 onLoadMoreHistory()")

        loadMoreHistory()
    }

    private fun loadMoreHistory() {
        // After a failure the reader retries explicitly, rather than every scroll asking again.
        // The flag is set before the request on the main thread, so a second call returns here.
        if (!state.value.historyPagination.canLoadMore) return
        mutableState.update { oldState ->
            oldState.copy(
                loadingMoreHistory = true,
            )
        }
        loadMoreRequests.tryEmit(Unit)
    }

    override fun onRetryLoadMoreHistory() {
        logManager.debug(TAG, "📝 onRetryLoadMoreHistory()")

        mutableState.update { oldState ->
            oldState.copy(
                loadMoreHistoryError = null,
            )
        }
        loadMoreHistory()
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
                // The failed action is over; the reload shows whether the server saved it.
                error = null,
            )
        }
        refreshRequests.update { oldVersion -> oldVersion + 1 }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
            )
        }
    }
}
