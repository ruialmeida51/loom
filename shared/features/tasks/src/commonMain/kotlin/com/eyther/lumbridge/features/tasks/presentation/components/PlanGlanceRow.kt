package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private const val DISABLED_ALPHA = 0.5f
private val GlanceRowMinimumHeight = 56.dp

/**
 * Something in the plan to see rather than tick. [onClick] opens the page it belongs to; without
 * [enabled], while chores are being chosen, it fades and does nothing.
 */
@Composable
internal fun PlanGlanceRow(
    glyph: Glyph,
    tone: LoomTone,
    title: String,
    detail: String,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    val opens = if (onClick == null) {
        Modifier
    } else {
        Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last, gap = gap)
            .then(opens)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = GlanceRowMinimumHeight)
            .padding(horizontal = LoomSpacing.medium, vertical = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        IconTile(glyph = glyph, tone = tone, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            if (detail.isNotEmpty())
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
        }
        trailing()
    }
}
