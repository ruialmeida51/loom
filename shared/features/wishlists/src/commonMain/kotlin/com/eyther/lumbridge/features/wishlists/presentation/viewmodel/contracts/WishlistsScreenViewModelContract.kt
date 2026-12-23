package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistConfirmationUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import kotlinx.coroutines.flow.StateFlow

abstract class WishlistsScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<WishlistsState>

    abstract fun onRefresh()

    abstract fun onSheet(sheet: WishlistSheetUi)

    abstract fun onSheetChanged(sheet: WishlistSheetUi)

    abstract fun onSaveSheet()

    abstract fun onCloseSheet()

    abstract fun onAddWish()

    abstract fun onEditWish(wish: WishDomain)

    abstract fun onReceived(wish: WishDomain, received: Boolean)

    abstract fun onTakeWish(wish: WishDomain)

    abstract fun onReleaseWish(wish: WishDomain)

    abstract fun onChipIn(wish: WishDomain)

    abstract fun onBuyer(wish: WishDomain, userId: String)

    abstract fun onPaidBack(wish: WishDomain, paidBack: Boolean)

    abstract fun onRemindGivers(wish: WishDomain)

    abstract fun onAddIdea(forUserId: String)

    abstract fun onQuickIdeaChanged(forUserId: String, title: String)

    abstract fun onSaveQuickIdea()

    abstract fun onIdeaShared(idea: GiftIdeaDomain, shared: Boolean)

    abstract fun onReminder(reminder: BirthdayReminderDomain)

    abstract fun onBirthdayRemoved()

    abstract fun onVisibleTo(memberId: String, visible: Boolean)

    abstract fun onAsk(confirmation: WishlistConfirmationUi)

    abstract fun onConfirm()

    abstract fun onDismissConfirmation()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
