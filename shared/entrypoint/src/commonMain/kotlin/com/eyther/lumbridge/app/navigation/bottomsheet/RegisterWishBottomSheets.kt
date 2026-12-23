package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.ChipInBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract

/** Your part of what a present costs. */
@Composable
internal fun RegisterWishBottomSheets(
    controller: BottomSheetController,
    viewModel: WishScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.partInput)
    controller.registerBottomSheet<WishlistsSheets.Part> {
        shown?.let { amount ->
            ChipInBottomSheet(
                amount = amount,
                openMinor = state.openMinor,
                hasPart = state.hasPart,
                currency = state.page.currency,
                busy = state.page.busy,
                error = state.page.actionError,
                onAmount = viewModel::onPartChanged,
                onSave = viewModel::onSavePart,
                onTakeBack = viewModel::onReleaseWish,
                onClose = viewModel::onClosePart,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
}
