package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class SetWishReceivedUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wishId: String, received: Boolean): AppResult<Unit> =
        wishlistsDataSource.setReceived(wishId = wishId, received = received)
}
