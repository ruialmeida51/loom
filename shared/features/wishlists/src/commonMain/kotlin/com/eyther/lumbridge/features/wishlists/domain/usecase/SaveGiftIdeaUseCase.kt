package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain

class SaveGiftIdeaUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(idea: GiftIdeaDomain): AppResult<Unit> = safeCall {
        wishlistsDataSource.saveIdea(idea = idea.validated()).getOrThrow()
    }
}
