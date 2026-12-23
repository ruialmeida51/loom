package com.eyther.lumbridge.features.wishlists.presentation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

/** What is open over your own list. One at a time. */
@Stable
sealed interface MyWishlistSheetUi {
    /** @param price As typed. */
    @Stable
    data class Wish(val wish: WishDomain, val price: String) : MyWishlistSheetUi

    @Stable
    data object Received : MyWishlistSheetUi

    @Stable
    data object Visibility : MyWishlistSheetUi
}
