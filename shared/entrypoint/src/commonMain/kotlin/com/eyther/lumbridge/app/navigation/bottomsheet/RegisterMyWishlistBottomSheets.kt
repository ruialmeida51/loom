package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.ReceivedBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.VisibilityBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.WishFormBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistScreenViewModelContract

/** A wish being written, what you got already, and who may look. */
@Composable
internal fun RegisterMyWishlistBottomSheets(
    controller: BottomSheetController,
    viewModel: MyWishlistScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.wishForm)
    controller.registerBottomSheet<WishlistsSheets.Wish> {
        shown?.let { form ->
            WishFormBottomSheet(
                form = form,
                currency = state.page.currency,
                busy = state.page.busy,
                error = state.sheetError,
                onChange = viewModel::onWishChanged,
                onSave = viewModel::onSaveWish,
                menu = if (form.wish.isNew) {
                    null
                } else {
                    {
                        RecordMenu(
                            enabled = !state.page.busy,
                            onEdit = null,
                            onDelete = { viewModel.onDeleteWish(wish = form.wish) },
                        )
                    }
                },
                onClose = viewModel::onCloseSheet,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
    controller.registerBottomSheet<WishlistsSheets.Received> {
        ReceivedBottomSheet(
            ticks = state.receivedTicks,
            busy = state.page.busy,
            error = state.sheetError,
            onTick = viewModel::onReceived,
            onClose = viewModel::onCloseSheet,
            onDismissError = viewModel::onDismissError,
        )
    }
    controller.registerBottomSheet<WishlistsSheets.Visibility> {
        VisibilityBottomSheet(
            ticks = state.visibilityTicks,
            busy = state.page.busy,
            error = state.sheetError,
            onTick = viewModel::onVisibleTo,
            onClose = viewModel::onCloseSheet,
            onDismissError = viewModel::onDismissError,
        )
    }
}
