package com.eyther.lumbridge.features.wishlists.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** Everything the signed-in person may know about the home's wishes. */
data class WishlistsDomain(
    val profiles: List<WishlistProfileDomain> = emptyList(),
    val wishes: List<WishDomain> = emptyList(),
    val ideas: List<GiftIdeaDomain> = emptyList(),
) {
    /** Someone who never opened this has no profile yet, which means the usual settings. */
    fun profile(userId: String): WishlistProfileDomain =
        profiles.firstOrNull { it.userId == userId } ?: WishlistProfileDomain(userId = userId)

    // Whether any idea is known to more people than the one who had it.
    val sharesIdeas: Boolean = ideas.any { it.shared }

    fun withProfile(profile: WishlistProfileDomain): WishlistsDomain =
        copy(profiles = profiles.filterNot { it.userId == profile.userId } + profile)

    fun withIdea(idea: GiftIdeaDomain): WishlistsDomain =
        copy(ideas = ideas.map { if (it.id == idea.id) idea else it })

    fun wish(id: String): WishDomain? = wishes.firstOrNull { it.id == id }

    fun openWishes(ownerId: String): List<WishDomain> =
        wishes.filter { it.ownerId == ownerId && !it.received }

    fun receivedWishes(ownerId: String): List<WishDomain> =
        wishes.filter { it.ownerId == ownerId && it.received }

    /** Without the ones a giver still sees after they were taken off the list. */
    fun listedWishes(ownerId: String): List<WishDomain> =
        openWishes(ownerId = ownerId).filterNot { it.removed }

    /** How many wishes somebody put on their list in the last week. */
    fun newWishCount(ownerId: String, today: LocalDate): Int =
        listedWishes(ownerId = ownerId).count { wish ->
            wish.createdOn != null && wish.createdOn.daysUntil(today) < NEW_FOR_DAYS
        }

    /** The received ones that came from somebody at home. */
    fun givenWishes(ownerId: String): List<WishDomain> =
        receivedWishes(ownerId = ownerId).filter { it.taken }

    fun openIdeas(forUserId: String): List<GiftIdeaDomain> =
        ideas.filter { it.forUserId == forUserId && it.givenOn == null }

    fun givenIdeas(forUserId: String): List<GiftIdeaDomain> =
        ideas
            .filter { it.forUserId == forUserId && it.givenOn != null }
            .sortedByDescending { it.givenOn }

    /** The first birthday to come among [userIds], with its day. */
    fun nextBirthday(userIds: List<String>, today: LocalDate): Pair<String, LocalDate>? =
        userIds
            .mapNotNull { id ->
                profile(userId = id).birthday?.let { id to it.next(today = today) }
            }
            .minByOrNull { (_, day) -> day }

    private companion object {
        const val NEW_FOR_DAYS = 7
    }
}
