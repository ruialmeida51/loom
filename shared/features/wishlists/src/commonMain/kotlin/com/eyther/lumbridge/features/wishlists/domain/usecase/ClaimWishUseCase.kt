package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class ClaimWishUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wishId: String, amountMinor: Long?): AppResult<Unit> =
        wishlistsDataSource.claim(wishId = wishId, amountMinor = amountMinor)
}
