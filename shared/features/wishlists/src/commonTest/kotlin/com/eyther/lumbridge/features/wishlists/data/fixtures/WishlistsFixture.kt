package com.eyther.lumbridge.features.wishlists.data.fixtures

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlinx.coroutines.flow.MutableStateFlow

/** Remembers what was saved, and only shows it once a test sends it through [lists]. */
class WishlistsFixture(first: AppResult<WishlistsDomain>) : WishlistsDataSource {
    val lists = MutableStateFlow(first)
    val savedProfiles = mutableListOf<WishlistProfileDomain>()
    val savedIdeas = mutableListOf<GiftIdeaDomain>()
    val claims = mutableListOf<Long?>()
    var offline = false

    override fun stream() = lists

    override suspend fun saveProfile(profile: WishlistProfileDomain): AppResult<Unit> {
        savedProfiles += profile
        return answer()
    }

    override suspend fun saveIdea(idea: GiftIdeaDomain): AppResult<Unit> {
        savedIdeas += idea
        return answer()
    }

    override suspend fun saveWish(wish: WishDomain) = answer()

    override suspend fun setReceived(wishId: String, received: Boolean) = answer()

    override suspend fun deleteWish(wishId: String) = answer()

    override suspend fun claim(wishId: String, amountMinor: Long?): AppResult<Unit> {
        claims += amountMinor
        return answer()
    }

    override suspend fun release(wishId: String) = answer()

    override suspend fun setBuyer(wishId: String, userId: String) = answer()

    override suspend fun setPaidBack(wishId: String, paidBack: Boolean) = answer()

    override suspend fun remindGivers(wishId: String) = answer()

    override suspend fun reveal(wishId: String) = answer()

    override suspend fun deleteIdea(ideaId: String) = answer()

    private fun answer(): AppResult<Unit> =
        if (offline) AppResult.Failure(CommonError.NoConnection()) else AppResult.Success(Unit)
}
