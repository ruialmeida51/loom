package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.SharedIdeasBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract

/** Which ideas for somebody the others may see. */
@Composable
internal fun RegisterGiftIdeasBottomSheets(
    controller: BottomSheetController,
    viewModel: GiftIdeasScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<WishlistsSheets.SharedIdeas> {
        SharedIdeasBottomSheet(
            ticks = state.sharingTicks,
            coGivers = state.coGivers,
            busy = state.page.busy,
            error = state.page.actionError,
            onTick = viewModel::onIdeaShared,
            onClose = viewModel::onCloseSharing,
            onDismissError = viewModel::onDismissError,
        )
    }
}
