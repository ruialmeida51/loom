package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentSet

private val PreviewRowHeight = 52.dp
private val QuantityMaximumWidth = 140.dp // Keeps a long quantity from hiding the name.

/**
 * The next few items of a list as one card, for screens outside Shopping. Tapping a row puts the
 * item in the basket; rows in [tickingIds] already look ticked while that is saved.
 */
@Composable
fun ShoppingPreview(
    items: ImmutableList<ShoppingItemDomain>,
    tickingIds: PersistentSet<String>,
    onTick: (item: ShoppingItemDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    LoomCard(
        modifier = modifier.testTag("home_shopping_card"),
        contentPadding = PaddingValues(),
        verticalArrangement = Arrangement.Top,
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) LoomDivider()
            PreviewRow(item = item, ticking = item.id in tickingIds, onTick = onTick)
        }
    }
}

@Composable
private fun PreviewRow(
    item: ShoppingItemDomain,
    ticking: Boolean,
    onTick: (item: ShoppingItemDomain) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = ticking,
                enabled = !ticking,
                role = Role.Checkbox,
                onValueChange = { onTick(item) },
            )
            .testTag("home_item_${item.id}")
            .heightIn(min = PreviewRowHeight)
            .padding(start = LoomSpacing.extraSmall, end = LoomSpacing.content),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckCircle(checked = ticking, onCheckedChange = null, muted = false)
        Text(
            modifier = Modifier.weight(1f),
            text = item.displayName(),
            style = MaterialTheme.typography.bodyLarge,
            color = if (ticking) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textDecoration = if (ticking) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.quantity.isNotBlank())
            Text(
                modifier = Modifier
                    .padding(start = LoomSpacing.small)
                    .widthIn(max = QuantityMaximumWidth),
                text = item.quantity,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
    }
}
