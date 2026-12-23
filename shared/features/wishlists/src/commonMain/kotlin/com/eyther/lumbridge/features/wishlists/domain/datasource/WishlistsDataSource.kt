package com.eyther.lumbridge.features.wishlists.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlinx.coroutines.flow.Flow

interface WishlistsDataSource {
    fun stream(): Flow<AppResult<WishlistsDomain>>

    suspend fun saveWish(wish: WishDomain): AppResult<Unit>

    suspend fun setReceived(wishId: String, received: Boolean): AppResult<Unit>

    suspend fun deleteWish(wishId: String): AppResult<Unit>

    /** Takes the whole present with null, or promises a part of its price. */
    suspend fun claim(wishId: String, amountMinor: Long?): AppResult<Unit>

    suspend fun release(wishId: String): AppResult<Unit>

    suspend fun setBuyer(wishId: String, userId: String): AppResult<Unit>

    suspend fun setPaidBack(wishId: String, paidBack: Boolean): AppResult<Unit>

    suspend fun remindGivers(wishId: String): AppResult<Unit>

    suspend fun reveal(wishId: String): AppResult<Unit>

    suspend fun saveIdea(idea: GiftIdeaDomain): AppResult<Unit>

    suspend fun deleteIdea(ideaId: String): AppResult<Unit>

    /** Saves the signed-in person's own birthday, reminder and who can see their list. */
    suspend fun saveProfile(profile: WishlistProfileDomain): AppResult<Unit>
}
