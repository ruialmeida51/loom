package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private val MinimumRowHeight = 56.dp // Compact single-line rows retain a full touch target.
private val MaximumSummaryWidth = 180.dp // Keep the row title readable on a compact phone.

private val IconTileSize = 36.dp
private val TrailingIconSize = 18.dp

/**
 * Compact navigation/action row; emphasisColor can identify a destructive action without relying on
 * colour alone. [leading] is for a picture, such as a person's avatar, in place of [glyph].
 * [trailingContent] keeps a popup's anchor beside its caret, or shows action
 * progress.
 */
@Composable
fun NavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    value: String? = null,
    glyph: Glyph? = null,
    glyphTone: LoomTone? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingGlyph: Glyph = Glyph.CHEVRON_RIGHT,
    emphasisColor: Color = Color.Unspecified,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val titleColor = if (emphasisColor == Color.Unspecified) {
        MaterialTheme.colorScheme.onSurface
    } else {
        emphasisColor
    }
    val iconColor = if (emphasisColor == Color.Unspecified) {
        MaterialTheme.colorScheme.primary
    } else {
        emphasisColor
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = MinimumRowHeight)
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        leading?.invoke()
        glyph?.let {
            // Icons sit in a squircle tile so a list of rows scans by shape and colour.
            IconTile(
                glyph = it,
                size = IconTileSize,
                tone = glyphTone,
                tint = if (emphasisColor == Color.Unspecified) null else iconColor,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = titleColor)
            if (description != null) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        value?.let {
            Text(
                modifier = Modifier.widthIn(max = MaximumSummaryWidth),
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (trailingContent != null) trailingContent()
        else
            LoomIcon(
                modifier = Modifier.size(TrailingIconSize),
                glyph = trailingGlyph,
                tint = MaterialTheme.colorScheme.outline,
                decorative = true,
            )
    }
}
