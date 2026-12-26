package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class ExpenseSearchScreenViewModelContract : LoomViewModel() {
    data class Params(val accountId: String)

    abstract val state: StateFlow<ExpenseSearchState>

    /** @param readerWord What the app calls its reader in the language on show. */
    abstract fun onQueryChanged(query: String, readerWord: String)

    abstract fun onRefresh()

    /** A record may have been edited or deleted since it was found. */
    abstract fun onContentChanged()

    abstract fun onLoadMore()

    abstract fun onRetryLoadMore()
}
