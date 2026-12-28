package com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class ShoppingHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<ShoppingHostState>

    /**
     * A receipt was scanned from here and its expense saved.
     *
     * @param amount As it is written for people, or null when it was saved before the app closed.
     */
    abstract fun onReceiptSaved(amount: String?, ticked: Int)

    abstract fun onFeedbackDismissed()
}
