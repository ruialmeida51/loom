package com.eyther.lumbridge.features.wishlists.presentation.model

import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

/** What is being written or chosen on top of the lists. One at a time. */
sealed interface WishlistSheetUi {
    /** @param price As typed. */
    data class Wish(val wish: WishDomain, val price: String) : WishlistSheetUi

    data class Part(val wishId: String, val amount: String) : WishlistSheetUi

    data class Idea(val idea: GiftIdeaDomain) : WishlistSheetUi

    data object Received : WishlistSheetUi

    data class SharedIdeas(val forUserId: String) : WishlistSheetUi

    data object Visibility : WishlistSheetUi

    data class Birthday(val birthday: BirthdayDomain) : WishlistSheetUi
}
