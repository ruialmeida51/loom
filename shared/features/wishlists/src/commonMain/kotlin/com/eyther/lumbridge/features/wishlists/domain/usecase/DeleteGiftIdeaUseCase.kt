package com.eyther.lumbridge.features.wishlists.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource

class DeleteGiftIdeaUseCase(private val wishlistsDataSource: WishlistsDataSource) {
    suspend operator fun invoke(ideaId: String): AppResult<Unit> =
        wishlistsDataSource.deleteIdea(ideaId = ideaId)
}
