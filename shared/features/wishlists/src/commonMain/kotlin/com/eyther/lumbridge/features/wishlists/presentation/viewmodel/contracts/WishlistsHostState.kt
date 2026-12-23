package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.deleteIdeaConfirmation
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate

/**
 * @param idea The gift idea being written, or null while its sheet is closed.
 * @param person Who the idea is for.
 */
data class WishlistsHostState(
    val today: LocalDate,
    val idea: GiftIdeaDomain? = null,
    val person: MemberDomain? = null,
    val coGivers: ImmutableList<MemberDomain> = persistentListOf(),
    val busy: Boolean = false,
    val asksToDelete: Boolean = false,
    val error: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val deleteConfirmation: DestructiveConfirmationUi? = if (asksToDelete && idea != null)
        deleteIdeaConfirmation(idea = idea)
    else null

    // A question over the sheet shows its own failure.
    val sheetError: TextResource? = if (asksToDelete) null else error
}
