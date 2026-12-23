package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.presentation.board.sprite
import com.eyther.lumbridge.games.shedwar.presentation.text.text

private const val OFF_ALPHA = 0.5f

/** One war to start, with how it went before. */
@Composable
internal fun WarRow(
    name: String,
    text: String,
    record: String,
    sprites: SpriteSheet,
    sprite: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else OFF_ALPHA),
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(LoomSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DockPicture(
                modifier = Modifier.size(56.dp),
                sprites = sprites,
                sprite = sprite,
                span = 74f,
            )
            Column(Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (record.isNotEmpty()) {
                    Text(
                        text = record,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            LoomIcon(
                modifier = Modifier.size(20.dp),
                glyph = Glyph.CHEVRON_RIGHT,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
    }
}
