package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import kotlinx.coroutines.flow.StateFlow

abstract class PersonWishlistScreenViewModelContract : LoomViewModel() {
    data class Params(val personId: String)

    abstract val state: StateFlow<PersonWishlistState>

    abstract fun onRefresh()

    abstract fun onTakeWish(wish: WishDomain)

    abstract fun onReleaseWish(wish: WishDomain)

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
