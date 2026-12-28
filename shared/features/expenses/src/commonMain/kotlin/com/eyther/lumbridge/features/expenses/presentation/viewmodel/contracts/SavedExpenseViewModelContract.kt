package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class SavedExpenseViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<SavedExpenseState>

    /**
     * Its form has saved and is closing.
     *
     * @param amount As it is written for people, or null when it was saved before the app closed.
     */
    abstract fun onExpenseSaved(amount: String?, ticked: Int)

    abstract fun onFeedbackDismissed()
}
