package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.revealWishConfirmation
import com.eyther.lumbridge.features.wishlists.presentation.model.WishActionUi

/** @param partInput The part being promised, as typed, or null while its sheet is closed. */
data class WishState(
    val page: WishlistsPageState,
    val wishId: String,
    val lastAction: WishActionUi? = null,
    val partInput: String? = null,
    val asksToReveal: Boolean = false,
) {
    val acting: WishActionUi? = if (page.busy) lastAction else null
    val wish: WishDomain? = page.lists.wish(id = wishId)
    val owner: MemberDomain? = wish?.let { page.member(id = it.ownerId) }
    val openMinor: Long = wish?.openMinor(userId = page.userId) ?: 0
    val hasPart: Boolean = wish?.claimOf(userId = page.userId) != null
    val revealConfirmation: DestructiveConfirmationUi? = if (asksToReveal)
        revealWishConfirmation(ownerName = owner?.name.orEmpty())
    else null
}
