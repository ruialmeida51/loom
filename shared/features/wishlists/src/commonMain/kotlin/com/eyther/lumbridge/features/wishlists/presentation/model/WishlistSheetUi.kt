package com.eyther.lumbridge.features.wishlists.presentation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

/** What is being written or chosen on top of the lists. One at a time. */
@Stable
sealed interface WishlistSheetUi {
    /** @param price As typed. */
    @Stable
    data class Wish(val wish: WishDomain, val price: String) : WishlistSheetUi

    @Stable
    data class Part(val wishId: String, val amount: String) : WishlistSheetUi

    @Stable
    data class Idea(val idea: GiftIdeaDomain) : WishlistSheetUi

    @Stable
    data object Received : WishlistSheetUi

    @Stable
    data class SharedIdeas(val forUserId: String) : WishlistSheetUi

    @Stable
    data object Visibility : WishlistSheetUi

    @Stable
    data class Birthday(val birthday: BirthdayDomain) : WishlistSheetUi
}
