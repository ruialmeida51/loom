package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class SetWishPaidBackUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wishId: String, paidBack: Boolean): AppResult<Unit> =
        wishlistsDataSource.setPaidBack(wishId = wishId, paidBack = paidBack)
}
