package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import kotlinx.coroutines.flow.StateFlow

abstract class RecurringExpensesViewModelContract : LoomViewModel() {

    abstract val state: StateFlow<RecurringExpensesState>

    /** What Money shows now: an account, and one of its two lists. */
    abstract fun onPageShown(account: ExpenseAccountDomain?, section: MoneySectionUi)

    abstract fun onContentChanged()

    abstract fun onRetry()

    abstract fun onDismissError()
}
