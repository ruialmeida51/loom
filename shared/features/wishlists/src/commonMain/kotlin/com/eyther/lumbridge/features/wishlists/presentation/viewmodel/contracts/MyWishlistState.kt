package com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.presentation.mapper.deleteWishConfirmation
import com.eyther.lumbridge.features.wishlists.presentation.model.MyWishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

data class MyWishlistState(
    val page: WishlistsPageState,
    val sheet: MyWishlistSheetUi? = null,
    val deleting: WishDomain? = null,
) {
    val wishForm: MyWishlistSheetUi.Wish? = when (sheet) {
        is MyWishlistSheetUi.Wish -> sheet
        MyWishlistSheetUi.Received,
        MyWishlistSheetUi.Visibility,
        null,
        -> null
    }
    val wishes: ImmutableList<WishDomain> = page.lists
        .openWishes(ownerId = page.userId)
        .toImmutableList()
    val received: ImmutableList<WishDomain> = page.lists
        .receivedWishes(ownerId = page.userId)
        .toImmutableList()
    val viewers: ImmutableList<MemberDomain> = page.others
        .filterNot { it.id in page.myProfile.hiddenFrom }
        .toImmutableList()
    val receivedTicks: ImmutableList<TickUi> = page.lists.wishes
        .filter { it.ownerId == page.userId }
        .map { TickUi(id = it.id, title = it.title, ticked = it.received) }
        .toImmutableList()
    val visibilityTicks: ImmutableList<TickUi> = page.others
        .map { person ->
            TickUi(
                id = person.id,
                title = person.name,
                ticked = person.id !in page.myProfile.hiddenFrom,
            )
        }
        .toImmutableList()
    val deleteConfirmation: DestructiveConfirmationUi? = deleting
        ?.let { deleteWishConfirmation(wish = it) }

    // A question over the sheet shows its own failure.
    val sheetError: TextResource? = if (deleting == null) page.actionError else null
}
