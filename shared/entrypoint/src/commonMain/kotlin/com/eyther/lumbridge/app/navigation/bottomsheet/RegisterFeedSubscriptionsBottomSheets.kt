package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.FeedSubscriptionSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.feed.presentation.components.FeedSubscriptionMenu
import com.eyther.lumbridge.features.feed.presentation.components.bottomsheet.FeedSubscriptionFormBottomSheet
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsScreenViewModelContract

/** A followed feed being added or changed. */
@Composable
internal fun RegisterFeedSubscriptionsBottomSheets(
    controller: BottomSheetController,
    viewModel: FeedSubscriptionsScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<FeedSubscriptionSheets.Form> {
        FeedSubscriptionFormBottomSheet(
            url = state.url,
            editing = state.editing != null,
            busy = state.busy,
            canSave = state.canSave,
            error = state.formError,
            onUrl = viewModel::onUrlChanged,
            onSave = viewModel::onSaveFeed,
            onClose = viewModel::onCloseForm,
            onDismissError = viewModel::onDismissError,
            menu = state.editing?.let { source ->
                {
                    FeedSubscriptionMenu(
                        enabled = !state.busy,
                        onRefresh = { viewModel.onRefreshFeed(subscription = source) },
                        onRemove = { viewModel.onRemoveFeed(subscription = source) },
                    )
                }
            },
        )
    }
}
