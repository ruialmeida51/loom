package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionStatusDomain
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_edit
import com.eyther.lumbridge.features.feed.generated.resources.feed_failed_since
import com.eyther.lumbridge.features.feed.generated.resources.feed_failed_since_yesterday
import com.eyther.lumbridge.features.feed.generated.resources.feed_refresh
import com.eyther.lumbridge.features.feed.generated.resources.feed_remove
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_failed
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_pending
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_ready
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_unsupported
import com.eyther.lumbridge.features.feed.presentation.model.FeedSubscriptionUi
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

// Match the overflow control while an individual feed refreshes.
private val RefreshTargetSize = 48.dp
private val RefreshIndicatorSize = 20.dp

/**
 * Editing stays available for sources with no articles; failures remain visible beside their name.
 */
@Composable
internal fun FeedSubscriptionRow(
    source: FeedSubscriptionUi,
    enabled: Boolean,
    loading: Boolean,
    onEdit: () -> Unit,
    onRefresh: () -> Unit,
    onRemove: () -> Unit,
) {
    val subscription = source.subscription
    val failed = subscription.status == FeedSubscriptionStatusDomain.REFRESH_FAILED ||
        subscription.status == FeedSubscriptionStatusDomain.UNSUPPORTED_PUBLISHER
    Row(
        modifier = Modifier.testTag("feed_subscription_card"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NavigationRow(
            modifier = Modifier.weight(1f).testTag("edit_feed_${subscription.id}"),
            title = subscription.publisher,
            description = statusText(source),
            glyphTint = if (failed) MaterialTheme.colorScheme.error else null,
            glyph = Glyph.FEED,
            enabled = enabled,
            onClick = onEdit,
            trailingContent = {},
        )
        if (loading) {
            Box(
                modifier = Modifier.size(RefreshTargetSize),
                contentAlignment = Alignment.Center,
            ) {
                ActionProgress(size = RefreshIndicatorSize)
            }
        } else {
            ActionMenu(
                modifier = Modifier.testTag("feed_subscription_actions_${subscription.id}"),
                items = listOf(
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.feed_edit),
                        onClick = onEdit,
                        enabled = enabled,
                    ),
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.feed_refresh),
                        onClick = onRefresh,
                        enabled = enabled,
                    ),
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.feed_remove),
                        onClick = onRemove,
                        enabled = enabled,
                        destructive = true,
                    ),
                ),
            )
        }
    }
}

/** Whether a source is up to date and, when it is not, since when. */
@Composable
private fun statusText(source: FeedSubscriptionUi): String =
    when (source.subscription.status) {
        FeedSubscriptionStatusDomain.PENDING -> stringResource(Res.string.feed_status_pending)
        FeedSubscriptionStatusDomain.READY -> stringResource(Res.string.feed_status_ready)
        FeedSubscriptionStatusDomain.UNSUPPORTED_PUBLISHER ->
            stringResource(Res.string.feed_status_unsupported)
        FeedSubscriptionStatusDomain.REFRESH_FAILED -> {
            val lastDay = source.lastLoadedOn
            when {
                lastDay == null || lastDay == source.today ->
                    stringResource(Res.string.feed_status_failed)
                lastDay.daysUntil(source.today) == 1 ->
                    stringResource(Res.string.feed_failed_since_yesterday)
                else ->
                    stringResource(
                        Res.string.feed_failed_since,
                        calendarShortDateText(date = lastDay, currentYear = source.today.year),
                    )
            }
        }
    }
