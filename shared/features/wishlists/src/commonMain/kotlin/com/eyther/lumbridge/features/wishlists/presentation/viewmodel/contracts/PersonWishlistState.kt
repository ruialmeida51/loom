package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

data class PersonWishlistState(
    val page: WishlistsPageState,
    val personId: String,
) {
    val person: MemberDomain? = page.member(id = personId)
    val coGivers: ImmutableList<MemberDomain> = page.othersThan(id = personId)
    val wishes: ImmutableList<WishDomain> = page.lists
        .openWishes(ownerId = personId)
        .toImmutableList()
    val received: ImmutableList<WishDomain> = page.lists
        .givenWishes(ownerId = personId)
        .toImmutableList()
}
