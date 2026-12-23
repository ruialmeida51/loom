package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.BirthdayBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.ChipInBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.GiftIdeaBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.TicksBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.WishFormBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.model.TickUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistConfirmationUi
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.wishlist_and
import com.eyther.lumbridge.shared.entrypoint.generated.resources.wishlist_received
import com.eyther.lumbridge.shared.entrypoint.generated.resources.wishlist_share_ideas
import com.eyther.lumbridge.shared.entrypoint.generated.resources.wishlist_visibility
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WishlistsSheetHost(
    viewModel: WishlistsScreenViewModelContract,
    content: @Composable () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    val shown = rememberLastOpen(value = state.sheet)
    LaunchedEffect(state.sheet == null) {
        if (state.sheet == null) controller.hideBottomSheet()
        else controller.showBottomSheet(WishlistsSheets.Open)
    }
    controller.registerBottomSheet<WishlistsSheets.Open> {
        shown?.let { WishlistSheet(sheet = it, state = state, viewModel = viewModel) }
    }
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = !state.busy,
        onDismissed = viewModel::onCloseSheet,
        content = content,
    )
    state.confirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_wishlist_action",
            onConfirm = viewModel::onConfirm,
            onDismiss = viewModel::onDismissConfirmation,
            error = state.actionError,
        )
    }
}

@Composable
private fun WishlistSheet(
    sheet: WishlistSheetUi,
    state: WishlistsState,
    viewModel: WishlistsScreenViewModelContract,
) {
    // A question over the sheet shows its own failure.
    val error = if (state.confirming == null) state.actionError else null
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
            if (names.size < 2) names.firstOrNull().orEmpty()
            else
                stringResource(
                    Res.string.wishlist_and,
                    names.dropLast(1).joinToString(),
                    names.last(),
                ),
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
