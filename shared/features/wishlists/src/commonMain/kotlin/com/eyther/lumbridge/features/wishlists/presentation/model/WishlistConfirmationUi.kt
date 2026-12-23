package com.eyther.lumbridge.features.wishlists.presentation.model

import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

/** What was asked for and waits for a yes. */
sealed interface WishlistConfirmationUi {
    data class DeleteWish(val wish: WishDomain) : WishlistConfirmationUi

    data class DeleteIdea(val idea: GiftIdeaDomain) : WishlistConfirmationUi

    data class Reveal(val wish: WishDomain) : WishlistConfirmationUi
}
