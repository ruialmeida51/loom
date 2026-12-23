package com.eyther.lumbridge.features.wishlists.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.ui_try_again
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsState
import org.jetbrains.compose.resources.stringResource

/** What every page about wishes shares: refreshing, what went wrong, and what was just done. */
@Composable
internal fun WishlistsPage(
    state: WishlistsState,
    viewModel: WishlistsScreenViewModelContract,
    tag: String,
    bottom: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
    ) {
        Column(Modifier.fillMaxSize().imePadding()) {
            LazyColumn(
                modifier = Modifier.weight(1f).testTag(tag),
                contentPadding = PaddingValues(LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
            ) {
                state.loadError?.let { message ->
                    item(key = "load_error") {
                        RetryNotice(
                            message = message,
                            onRetry = viewModel::onRefresh,
                            retryText = stringResource(Res.string.ui_try_again),
                        )
                    }
                }
                // A sheet or a question shows its own failure.
                if (state.sheet == null && state.asked == null)
                    state.actionError?.let { message ->
                        item(key = "action_error") {
                            ErrorNotice(message = message, onDismiss = viewModel::onDismissError)
                        }
                    }
                if (state.loaded) content()
                if (state.loading) item(key = "loading") { LoadingRows() }
            }
            if (state.loaded) bottom?.invoke()
        }
    }
}
