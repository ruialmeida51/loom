package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.presentation.model.MyWishlistSheetUi
import kotlinx.coroutines.flow.StateFlow

abstract class MyWishlistScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<MyWishlistState>

    abstract fun onRefresh()

    abstract fun onAddWish()

    abstract fun onEditWish(wish: WishDomain)

    abstract fun onSheet(sheet: MyWishlistSheetUi)

    abstract fun onWishChanged(form: MyWishlistSheetUi.Wish)

    abstract fun onSaveWish()

    abstract fun onCloseSheet()

    abstract fun onReceived(wishId: String, received: Boolean)

    abstract fun onVisibleTo(memberId: String, visible: Boolean)

    abstract fun onDeleteWish(wish: WishDomain)

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
