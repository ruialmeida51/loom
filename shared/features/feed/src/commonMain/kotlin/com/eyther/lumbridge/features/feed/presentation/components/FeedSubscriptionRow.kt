package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.features.feed.domain.model.FeedSubscriptionStatusDomain
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_failed_since
import com.eyther.lumbridge.features.feed.generated.resources.feed_failed_since_yesterday
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_failed
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_pending
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_ready
import com.eyther.lumbridge.features.feed.generated.resources.feed_status_unsupported
import com.eyther.lumbridge.features.feed.presentation.model.FeedSubscriptionUi
import kotlinx.datetime.daysUntil
import org.jetbrains.compose.resources.stringResource

private val RefreshIndicatorSize = 20.dp

/** A followed source, opened to change it. A failure stays visible beside its name. */
@Composable
internal fun FeedSubscriptionRow(
    source: FeedSubscriptionUi,
    enabled: Boolean,
    loading: Boolean,
    onEdit: () -> Unit,
) {
    val subscription = source.subscription
    val failed = subscription.status == FeedSubscriptionStatusDomain.REFRESH_FAILED ||
        subscription.status == FeedSubscriptionStatusDomain.UNSUPPORTED_PUBLISHER
    NavigationRow(
        modifier = Modifier.testTag("edit_feed_${subscription.id}"),
        title = subscription.publisher,
        description = statusText(source),
        glyphTint = if (failed) MaterialTheme.colorScheme.error else null,
        glyph = Glyph.FEED,
        enabled = enabled,
        onClick = onEdit,
        trailingContent = if (loading) {
            { ActionProgress(size = RefreshIndicatorSize) }
        } else {
            null
        },
    )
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
