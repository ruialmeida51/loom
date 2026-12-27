package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

// The room of the circle at the start of a row, for whatever stands in its place.
internal val TaskLeadingSlot = 48.dp

// For what cannot be chosen while chores are being selected.
internal const val PLAN_DISABLED_ALPHA = 0.5f
private val RowMinimumHeight = 60.dp

/** How every chore in the plan is laid out: its circle, what it is and whose it is. */
@Composable
internal fun TaskRowLayout(
    title: String,
    detail: String,
    muted: Boolean,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    detailModifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = RowMinimumHeight)
            // The circle's own touch target brings it to the card's inner edge.
            .padding(start = LoomSpacing.extraSmall, end = LoomSpacing.content),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        leading()
        Column(modifier = Modifier.weight(1f).padding(vertical = LoomSpacing.small)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                textDecoration = if (muted) TextDecoration.LineThrough else null,
                color = if (muted) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            Text(
                modifier = detailModifier,
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing()
    }
}
