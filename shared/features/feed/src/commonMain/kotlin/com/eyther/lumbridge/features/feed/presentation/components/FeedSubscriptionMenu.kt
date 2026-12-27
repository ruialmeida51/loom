package com.eyther.lumbridge.features.feed.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_refresh
import com.eyther.lumbridge.features.feed.generated.resources.feed_remove

/** The dots of a source's own sheet: load it again, or stop following it. */
@Composable
fun FeedSubscriptionMenu(
    enabled: Boolean,
    onRefresh: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ActionMenu(
        modifier = modifier.testTag("feed_subscription_menu"),
        heading = true,
        items = listOf(
            ActionMenuItem(
                text = TextResource.Resource(Res.string.feed_refresh),
                enabled = enabled,
                onClick = onRefresh,
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.feed_remove),
                enabled = enabled,
                destructive = true,
                onClick = onRemove,
            ),
        ),
    )
}
