package com.eyther.lumbridge.features.wishlists.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.ui_try_again
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsPageState
import org.jetbrains.compose.resources.stringResource

/**
 * What every page about wishes shares: refreshing, what went wrong, and what was just done.
 *
 * @param showsActionError False while a sheet or a question is open, which shows its own.
 */
@Composable
internal fun WishlistsPage(
    page: WishlistsPageState,
    tag: String,
    onRefresh: () -> Unit,
    onDismissError: () -> Unit,
    onFeedbackDismissed: () -> Unit,
    showsActionError: Boolean = true,
    bottom: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    PullToRefreshContentContainer(
        isRefreshing = page.refreshing,
        onRefresh = onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = page.feedback, onDismiss = onFeedbackDismissed)
        },
        floatingActionButton = floatingActionButton,
    ) {
        Column(Modifier.fillMaxSize().imePadding()) {
            LazyColumn(
                modifier = Modifier.weight(1f).testTag(tag),
                contentPadding = rootContentPadding(
                    bottom = if (floatingActionButton == null) LoomSpacing.content
                    else FloatingActionContentPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
            ) {
                page.loadError?.let { message ->
                    item(key = "load_error") {
                        RetryNotice(
                            message = message,
                            onRetry = onRefresh,
                            retryText = stringResource(Res.string.ui_try_again),
                        )
                    }
                }
                if (showsActionError)
                    page.actionError?.let { message ->
                        item(key = "action_error") {
                            ErrorNotice(message = message, onDismiss = onDismissError)
                        }
                    }
                if (page.loaded) content()
                if (page.loading) item(key = "loading") { LoadingRows() }
            }
            if (page.loaded) bottom?.invoke()
        }
    }
}
