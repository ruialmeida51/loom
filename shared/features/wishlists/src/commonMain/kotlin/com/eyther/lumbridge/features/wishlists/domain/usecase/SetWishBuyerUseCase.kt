package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class SetWishBuyerUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wishId: String, userId: String): AppResult<Unit> =
        wishlistsDataSource.setBuyer(wishId = wishId, userId = userId)
}
