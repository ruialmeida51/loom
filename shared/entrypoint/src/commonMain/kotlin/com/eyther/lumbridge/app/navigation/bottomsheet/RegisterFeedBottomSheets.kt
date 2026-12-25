package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.FeedSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.feed.presentation.components.bottomsheet.FollowFeedBottomSheet
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedScreenViewModelContract

/** The address of a feed to follow. */
@Composable
internal fun RegisterFeedBottomSheets(
    controller: BottomSheetController,
    viewModel: FeedScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<FeedSheets.FollowFeed> {
        FollowFeedBottomSheet(
            url = state.url,
            busy = state.busy,
            formError = state.formError,
            canFollow = state.canFollow,
            onUrl = viewModel::onUrlChanged,
            onShowFollow = viewModel::onFollowSheetVisibilityChanged,
            onDismiss = viewModel::onDismissError,
            onFollow = viewModel::onFollowFeed,
        )
    }
}
