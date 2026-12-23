package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import kotlinx.coroutines.flow.StateFlow

abstract class ExpensesScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<ExpensesState>

    abstract fun onAccountsVisibilityChanged(value: Boolean)

    abstract fun onAccountSelected(id: String)

    abstract fun onArchiveAccount(account: ExpenseAccountDomain)

    abstract fun onDeleteAccountRequested(account: ExpenseAccountDomain)

    abstract fun onCancelDeleteAccount()

    abstract fun onConfirmDeleteAccount()

    abstract fun onDeleteExpenseRequested(expense: ExpenseDomain)

    abstract fun onDeleteSettlementRequested(settlement: SettlementDomain)

    abstract fun onEntryDeleteCancelled()

    abstract fun onEntryDeleteConfirmed()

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
