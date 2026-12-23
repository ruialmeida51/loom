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

private val IconTileSize = 40.dp
private val RowTextGap = 2.dp
private val TrailingIconSize = 18.dp

/**
 * Compact navigation/action row. [glyphTint] marks just the icon: red for a destructive action or
 * a source that failed, whose words say the same. [leading] is
 * for a picture, such as a person's avatar, in place of [glyph]. [trailingContent] keeps a popup's
 * anchor beside its caret, or shows action progress.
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
    glyphTint: Color? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingGlyph: Glyph = Glyph.CHEVRON_RIGHT,
    trailingContent: (@Composable () -> Unit)? = null,
) {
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
                tint = glyphTint,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(RowTextGap),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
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
