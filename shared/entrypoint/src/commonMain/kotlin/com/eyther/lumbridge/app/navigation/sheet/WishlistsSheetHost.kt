package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.WishlistSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract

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
