package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.BirthdayBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract

/** Your own birthday. */
@Composable
internal fun RegisterWishlistsBottomSheets(
    controller: BottomSheetController,
    viewModel: WishlistsScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.birthdayInput)
    controller.registerBottomSheet<WishlistsSheets.Birthday> {
        shown?.let { birthday ->
            BirthdayBottomSheet(
                birthday = birthday,
                busy = state.page.busy,
                error = state.page.actionError,
                onChange = viewModel::onBirthdayChanged,
                onSave = viewModel::onSaveBirthday,
                onClose = viewModel::onCloseBirthday,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
}
