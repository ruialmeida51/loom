package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlinx.coroutines.flow.Flow

class GetWishlistsStreamUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    operator fun invoke(): Flow<AppResult<WishlistsDomain>> = wishlistsDataSource.stream()
}
