package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

data class GiftIdeasState(
    val page: WishlistsPageState,
    val personId: String,
    val quickIdea: GiftIdeaDomain? = null,
    val showsSharing: Boolean = false,
) {
    val person: MemberDomain? = page.member(id = personId)
    val coGivers: ImmutableList<MemberDomain> = page.othersThan(id = personId)
    val ideas: ImmutableList<GiftIdeaDomain> = page.lists
        .openIdeas(forUserId = personId)
        .toImmutableList()
    val given: ImmutableList<GiftIdeaDomain> = page.lists
        .givenIdeas(forUserId = personId)
        .toImmutableList()
    val sharingTicks: ImmutableList<TickUi> = ideas
        .filter { it.authorId == page.userId }
        .map { TickUi(id = it.id, title = it.title, ticked = it.shared) }
        .toImmutableList()
}
