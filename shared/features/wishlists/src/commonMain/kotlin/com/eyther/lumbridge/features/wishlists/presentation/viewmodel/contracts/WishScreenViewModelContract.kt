package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class WishScreenViewModelContract : LoomViewModel() {
    data class Params(val wishId: String)

    abstract val state: StateFlow<WishState>

    abstract fun onRefresh()

    abstract fun onTakeWish()

    abstract fun onReleaseWish()

    abstract fun onChipIn()

    abstract fun onPartChanged(amount: String)

    abstract fun onSavePart()

    abstract fun onClosePart()

    abstract fun onBuyer(userId: String)

    abstract fun onPaidBack(paidBack: Boolean)

    abstract fun onRemindGivers()

    abstract fun onReveal()

    abstract fun onConfirmReveal()

    abstract fun onDismissReveal()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
