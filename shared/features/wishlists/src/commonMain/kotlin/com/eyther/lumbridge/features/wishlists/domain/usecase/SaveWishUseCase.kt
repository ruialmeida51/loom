package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain

class SaveWishUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(wish: WishDomain): AppResult<Unit> = safeCall {
        wishlistsDataSource.saveWish(wish = wish.validated()).getOrThrow()
    }
}
