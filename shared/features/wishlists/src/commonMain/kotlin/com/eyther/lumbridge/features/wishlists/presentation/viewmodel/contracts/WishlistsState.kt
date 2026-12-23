package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.toUi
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
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val sheet: WishlistSheetUi? = null,
    val confirming: WishlistConfirmationUi? = null,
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
    val confirmation: DestructiveConfirmationUi? = confirming?.toUi(
        ownerName = { wish -> members.firstOrNull { it.id == wish.ownerId }?.name.orEmpty() },
    )

    fun member(id: String): MemberDomain? = members.firstOrNull { it.id == id }

    /** Everyone at home but the signed-in person and [id], who the secret is kept from. */
    fun othersThan(id: String): List<MemberDomain> = others.filter { it.id != id }
}
