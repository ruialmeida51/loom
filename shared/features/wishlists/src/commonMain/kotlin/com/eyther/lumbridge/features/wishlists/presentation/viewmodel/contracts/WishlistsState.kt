package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishActionUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistConfirmationUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class WishlistsState(
    val userId: String,
    val currency: String,
    val today: LocalDate,
    val lists: WishlistsDomain = WishlistsDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val loading: Boolean = true,
    // False until the lists came once: nothing may be shown or changed before that.
    val loaded: Boolean = false,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val acting: WishActionUi? = null,
    val quickIdea: GiftIdeaDomain? = null,
    val sheet: WishlistSheetUi? = null,
    val asked: WishlistConfirmationUi? = null,
    val loadError: TextResource? = null,
    val actionError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val others: ImmutableList<MemberDomain> = members
        .filter { it.active && it.id != userId }
        .toImmutableList()
    val myProfile: WishlistProfileDomain = lists.profile(userId = userId)
    val viewers: ImmutableList<MemberDomain> = others
        .filterNot { it.id in myProfile.hiddenFrom }
        .toImmutableList()
    val nextBirthday: Pair<MemberDomain, LocalDate>? = lists
        .nextBirthday(userIds = others.map { it.id }, today = today)
        ?.let { (id, day) -> others.first { it.id == id } to day }
    val confirmation: DestructiveConfirmationUi? = asked?.toUi(
        ownerName = { wish -> members.firstOrNull { it.id == wish.ownerId }?.name.orEmpty() },
    )

    /** The title being typed for [forUserId], who may not be the one it was started for. */
    fun quickIdeaTitle(forUserId: String): String =
        if (quickIdea?.forUserId == forUserId) quickIdea.title else ""

    fun member(id: String): MemberDomain? = members.firstOrNull { it.id == id }

    /** Everyone at home but the signed-in person and [id], who the secret is kept from. */
    fun othersThan(id: String): List<MemberDomain> = others.filter { it.id != id }
}
