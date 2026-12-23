package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class RemindWishGiversUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wishId: String): AppResult<Unit> =
        wishlistsDataSource.remindGivers(wishId = wishId)
}
