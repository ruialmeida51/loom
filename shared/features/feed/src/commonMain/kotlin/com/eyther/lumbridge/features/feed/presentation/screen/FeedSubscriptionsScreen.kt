package com.eyther.lumbridge.features.feed.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.AddRow
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionDomain
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_add
import com.eyther.lumbridge.features.feed.generated.resources.feed_no_subscriptions
import com.eyther.lumbridge.features.feed.generated.resources.feed_retry
import com.eyther.lumbridge.features.feed.presentation.components.FeedSubscriptionRow
import com.eyther.lumbridge.features.feed.presentation.model.FeedSubscriptionUi
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
fun FeedSubscriptionsScreen(viewModel: FeedSubscriptionsScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
    ) {
        InnerFeedSubscriptionsScreen(
            items = state.sources,
            loading = state.loading,
            hasLoaded = state.hasLoaded,
            busy = state.busy,
            busyId = state.busyId,
            error = state.displayError,
            onAdd = viewModel::onAddFeed,
            onEdit = viewModel::onEditFeed,
            onRefresh = viewModel::onRefreshFeed,
            onRemove = viewModel::onRemoveFeed,
            onRetry = viewModel::onRefresh,
            onDismiss = viewModel::onDismissError,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_remove_feed",
            onConfirm = viewModel::onConfirmRemoval,
            onDismiss = viewModel::onDismissRemoval,
        )
    }
}

@Composable
private fun InnerFeedSubscriptionsScreen(
    items: ImmutableList<FeedSubscriptionUi>,
    loading: Boolean,
    hasLoaded: Boolean,
    busy: Boolean,
    busyId: String?,
    error: TextResource?,
    onAdd: () -> Unit,
    onEdit: (subscription: FeedSubscriptionDomain) -> Unit,
    onRefresh: (subscription: FeedSubscriptionDomain) -> Unit,
    onRemove: (subscription: FeedSubscriptionDomain) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("feed_subscriptions"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.feed_retry),
                )
            }
        }
        if (loading) item(key = "loading") { LoadingCard() }
        else {
            if (hasLoaded && items.isEmpty() && error == null)
                item(key = "empty") {
                    Text(
                        text = stringResource(Res.string.feed_no_subscriptions),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            item(key = "sources") {
                GroupedSurface {
                    items.forEach { source ->
                        FeedSubscriptionRow(
                            source = source,
                            enabled = !busy,
                            loading = busyId == source.subscription.id,
                            onEdit = { onEdit(source.subscription) },
                            onRefresh = { onRefresh(source.subscription) },
                            onRemove = { onRemove(source.subscription) },
                        )
                        LoomDivider()
                    }
                    AddRow(
                        modifier = Modifier.testTag("add_feed"),
                        title = stringResource(Res.string.feed_add),
                        enabled = !busy,
                        onClick = onAdd,
                    )
                }
            }
        }
    }
}
