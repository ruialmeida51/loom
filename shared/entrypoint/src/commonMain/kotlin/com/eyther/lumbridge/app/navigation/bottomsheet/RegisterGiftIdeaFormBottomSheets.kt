package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.RecordMenu
import com.eyther.lumbridge.app.navigation.model.sheet.WishlistsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet.GiftIdeaBottomSheet
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsHostViewModelContract

/** A gift idea being written or changed. */
@Composable
internal fun RegisterGiftIdeaFormBottomSheets(
    controller: BottomSheetController,
    viewModel: WishlistsHostViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val shown = rememberLastOpen(value = state.idea)
    controller.registerBottomSheet<WishlistsSheets.Idea> {
        shown?.let { idea ->
            GiftIdeaBottomSheet(
                idea = idea,
                coGivers = state.coGivers,
                ownerName = state.person?.name.orEmpty(),
                today = state.today,
                busy = state.busy,
                error = state.sheetError,
                onChange = viewModel::onIdeaChanged,
                onSave = viewModel::onSaveIdea,
                menu = if (idea.isNew) {
                    null
                } else {
                    {
                        RecordMenu(
                            enabled = !state.busy,
                            onEdit = null,
                            onDelete = viewModel::onDeleteIdea,
                        )
                    }
                },
                onClose = viewModel::onCloseIdea,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
}
