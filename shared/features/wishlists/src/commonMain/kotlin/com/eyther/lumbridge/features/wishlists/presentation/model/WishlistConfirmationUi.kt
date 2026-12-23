package com.eyther.lumbridge.features.wishlists.presentation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

/** What was asked for and waits for a yes. */
@Stable
sealed interface WishlistConfirmationUi {
    @Stable
    data class DeleteWish(val wish: WishDomain) : WishlistConfirmationUi

    @Stable
    data class DeleteIdea(val idea: GiftIdeaDomain) : WishlistConfirmationUi

    @Stable
    data class Reveal(val wish: WishDomain) : WishlistConfirmationUi
}
