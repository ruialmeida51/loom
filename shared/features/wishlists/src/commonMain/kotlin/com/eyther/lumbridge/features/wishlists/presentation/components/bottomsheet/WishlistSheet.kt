package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wishlist_received
import com.eyther.lumbridge.features.wishlists.generated.resources.wishlist_share_ideas
import com.eyther.lumbridge.features.wishlists.generated.resources.wishlist_visibility
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistConfirmationUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

/** Whichever sheet is open over the lists. */
@Composable
fun WishlistSheet(
    sheet: WishlistSheetUi,
    state: WishlistsState,
    viewModel: WishlistsScreenViewModelContract,
) {
    // A question over the sheet shows its own failure.
    val error = if (state.asked == null) state.actionError else null
    when (sheet) {
        is WishlistSheetUi.Wish ->
            WishFormBottomSheet(
                form = sheet,
                currency = state.currency,
                busy = state.busy,
                error = error,
                onChange = viewModel::onSheetChanged,
                onSave = viewModel::onSaveSheet,
                onDelete = {
                    viewModel.onAsk(WishlistConfirmationUi.DeleteWish(wish = sheet.wish))
                },
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
        is WishlistSheetUi.Part -> {
            val wish = state.lists.wish(id = sheet.wishId) ?: return
            ChipInBottomSheet(
                form = sheet,
                openMinor = wish.openMinor(userId = state.userId),
                hasPart = wish.claimOf(userId = state.userId) != null,
                currency = state.currency,
                busy = state.busy,
                error = error,
                onChange = viewModel::onSheetChanged,
                onSave = viewModel::onSaveSheet,
                onTakeBack = { viewModel.onReleaseWish(wish = wish) },
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
        }
        is WishlistSheetUi.Idea ->
            GiftIdeaBottomSheet(
                idea = sheet.idea,
                coGivers = state.othersThan(id = sheet.idea.forUserId).toImmutableList(),
                ownerName = state.member(id = sheet.idea.forUserId)?.name.orEmpty(),
                today = state.today,
                busy = state.busy,
                error = error,
                onChange = { viewModel.onSheetChanged(sheet.copy(idea = it)) },
                onSave = viewModel::onSaveSheet,
                onDelete = {
                    viewModel.onAsk(WishlistConfirmationUi.DeleteIdea(idea = sheet.idea))
                },
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
        WishlistSheetUi.Received -> ReceivedSheet(state = state, viewModel = viewModel)
        is WishlistSheetUi.SharedIdeas ->
            SharedIdeasSheet(
                forUserId = sheet.forUserId,
                state = state,
                viewModel = viewModel,
            )
        WishlistSheetUi.Visibility ->
            TicksBottomSheet(
                title = stringResource(Res.string.wishlist_visibility),
                ticks = state.others
                    .map { person ->
                        TickUi(
                            id = person.id,
                            title = person.name,
                            ticked = person.id !in state.myProfile.hiddenFrom,
                        )
                    }
                    .toImmutableList(),
                busy = state.busy,
                error = state.actionError,
                onTick = viewModel::onVisibleTo,
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
        is WishlistSheetUi.Birthday ->
            BirthdayBottomSheet(
                birthday = sheet.birthday,
                busy = state.busy,
                error = error,
                onChange = { viewModel.onSheetChanged(sheet.copy(birthday = it)) },
                onSave = viewModel::onSaveSheet,
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
    }
}

@Composable
private fun ReceivedSheet(state: WishlistsState, viewModel: WishlistsScreenViewModelContract) {
    val mine = state.lists.wishes.filter { it.ownerId == state.userId }
    TicksBottomSheet(
        title = stringResource(Res.string.wishlist_received),
        ticks = mine
            .map { TickUi(id = it.id, title = it.title, ticked = it.received) }
            .toImmutableList(),
        busy = state.busy,
        error = state.actionError,
        onTick = { id, received ->
            viewModel.onReceived(wish = mine.first { it.id == id }, received = received)
        },
        onClose = viewModel::onCloseSheet,
        onDismissError = viewModel::onDismissError,
    )
}

@Composable
private fun SharedIdeasSheet(
    forUserId: String,
    state: WishlistsState,
    viewModel: WishlistsScreenViewModelContract,
) {
    val mine = state.lists
        .openIdeas(forUserId = forUserId)
        .filter { it.authorId == state.userId }
    val names = state.othersThan(id = forUserId).map { it.name }
    TicksBottomSheet(
        title = stringResource(
            Res.string.wishlist_share_ideas,
            joinedText(names),
        ),
        ticks = mine
            .map { TickUi(id = it.id, title = it.title, ticked = it.shared) }
            .toImmutableList(),
        busy = state.busy,
        error = state.actionError,
        onTick = { id, shared ->
            viewModel.onIdeaShared(idea = mine.first { it.id == id }, shared = shared)
        },
        onClose = viewModel::onCloseSheet,
        onDismissError = viewModel::onDismissError,
    )
}
