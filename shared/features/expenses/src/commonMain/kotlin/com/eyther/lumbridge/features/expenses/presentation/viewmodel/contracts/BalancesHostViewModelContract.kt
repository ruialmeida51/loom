package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import kotlinx.coroutines.flow.StateFlow

abstract class BalancesHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<BalancesHostState>

    abstract fun onAccountSelected(id: String)

    /** Asked for from elsewhere, such as a notification: waits for a write being saved. */
    abstract fun onAccountRequested(id: String)

    abstract fun onReorderAccounts(ids: List<String>)

    abstract fun onArchiveAccount(account: ExpenseAccountDomain)

    abstract fun onDeleteAccountRequested(account: ExpenseAccountDomain)

    abstract fun onCancelDeleteAccount()

    abstract fun onConfirmDeleteAccount()

    /** An expense was deleted on its own screen: says so and reloads. */
    abstract fun onExpenseDeleted()

    /** A payment was deleted on its own screen: says so and reloads. */
    abstract fun onPaymentDeleted()

    /** The reader scrolled near the end of the loaded ledger. */
    abstract fun onLoadMoreHistory()

    abstract fun onRetryLoadMoreHistory()

    abstract fun onContentChanged()

    abstract fun onRefresh()

    abstract fun onDismissError()

    /** Shares the selected account's balances, with a summary of what was spent for trips. */
    abstract fun onShareBalances()

    abstract fun onShareHandled()

    /** Records the whole of a suggested repayment, dated today. */
    abstract fun onSettle(suggestion: SuggestedSettlementDomain)

    abstract fun onUndoSettle()

    abstract fun onDismissFeedback()
}
