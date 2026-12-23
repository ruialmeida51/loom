package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishClaimDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Like the server, it never says anything about the claims on the signed-in person's wishes. */
class DemoWishlistsDataSource(private val store: DemoHouseholdStore) : WishlistsDataSource {
    private val userId = store.context.userId

    override fun stream() = store.wishlists.map { lists ->
        AppResult.Success(lists.copy(wishes = lists.wishes.map { it.asSeenByUser() }))
    }

    override suspend fun saveWish(wish: WishDomain) = safeCall {
        val saved = wish.copy(
            createdOn = wish.createdOn ?: today(store.context.timeZone),
            version = wish.version + 1,
        )
        store.wishlists.update { lists ->
            lists.copy(wishes = lists.wishes.replacing(item = saved) { it.id == wish.id })
        }
    }

    override suspend fun setReceived(wishId: String, received: Boolean) = safeCall {
        changeWish(id = wishId) { it.copy(received = received) }
    }

    override suspend fun deleteWish(wishId: String) = safeCall {
        store.wishlists.update { lists ->
            lists.copy(wishes = lists.wishes.filterNot { it.id == wishId })
        }
    }

    override suspend fun claim(wishId: String, amountMinor: Long?) = safeCall {
        changeWish(id = wishId) { wish ->
            requireDomain(
                amountMinor == null || amountMinor <= wish.openMinor(userId = userId),
            ) {
                WishlistsError.TooMuch()
            }
            val others = wish.claims.orEmpty().filterNot { it.userId == userId }
            val mine = wish.claimOf(userId = userId)
                ?.copy(amountMinor = amountMinor)
                ?: WishClaimDomain(userId = userId, amountMinor = amountMinor)
            wish.copy(claims = listOf(mine) + others)
        }
    }

    override suspend fun release(wishId: String) = safeCall {
        changeWish(id = wishId) { wish ->
            wish.copy(claims = wish.claims.orEmpty().filterNot { it.userId == userId })
        }
    }

    override suspend fun setBuyer(wishId: String, userId: String) = safeCall {
        changeWish(id = wishId) { wish ->
            wish.copy(
                claims = wish.claims.orEmpty().map { claim ->
                    claim.copy(buyer = claim.userId == userId, paidBack = false)
                },
            )
        }
    }

    override suspend fun setPaidBack(wishId: String, paidBack: Boolean) = safeCall {
        changeWish(id = wishId) { wish ->
            wish.copy(
                claims = wish.claims.orEmpty().map { claim ->
                    if (claim.userId == userId) claim.copy(paidBack = paidBack) else claim
                },
            )
        }
    }

    override suspend fun remindGivers(wishId: String) = AppResult.Success(Unit)

    override suspend fun reveal(wishId: String) = safeCall {
        changeWish(id = wishId) { it.copy(revealed = true) }
    }

    override suspend fun saveIdea(idea: GiftIdeaDomain) = safeCall {
        val saved = idea.copy(version = idea.version + 1)
        store.wishlists.update { lists ->
            lists.copy(ideas = lists.ideas.replacing(item = saved) { it.id == idea.id })
        }
    }

    override suspend fun deleteIdea(ideaId: String) = safeCall {
        store.wishlists.update { lists ->
            lists.copy(ideas = lists.ideas.filterNot { it.id == ideaId })
        }
    }

    override suspend fun saveProfile(profile: WishlistProfileDomain) = safeCall {
        store.wishlists.update { lists ->
            lists.copy(
                profiles = lists.profiles.replacing(item = profile) {
                    it.userId == profile.userId
                },
            )
        }
    }

    private fun WishDomain.asSeenByUser(): WishDomain =
        if (ownerId == userId && !revealed) copy(claims = null) else this

    private fun changeWish(id: String, change: (wish: WishDomain) -> WishDomain) {
        store.wishlists.update { lists ->
            lists.copy(wishes = lists.wishes.map { if (it.id == id) change(it) else it })
        }
    }
}
