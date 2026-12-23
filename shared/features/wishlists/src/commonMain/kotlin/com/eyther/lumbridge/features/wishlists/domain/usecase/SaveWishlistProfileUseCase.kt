package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain

class SaveWishlistProfileUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(profile: WishlistProfileDomain): AppResult<Unit> =
        wishlistsDataSource.saveProfile(profile = profile)
}
