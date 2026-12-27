package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/**
 * A card with a picture, for everything there is to choose or to look at here.
 *
 * @param over a small line above the title.
 * @param tag a line in the accent colour under the rest.
 * @param pips how many there are, out of how many.
 * @param marked is the chosen one, or a special one.
 */
@Composable
internal fun StormRow(
    title: String,
    modifier: Modifier = Modifier,
    text: String? = null,
    over: String? = null,
    tag: String? = null,
    pips: Pair<Int, Int>? = null,
    marked: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    picture: (@Composable () -> Unit)? = null,
) {
    val colours = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.6f)
            .then(
                if (onClick == null) {
                    Modifier
                } else {
                    Modifier
                        .clip(MaterialTheme.shapes.large)
                        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                },
            ),
        shape = MaterialTheme.shapes.large,
        color = colours.surfaceContainerLow,
        border = if (marked) BorderStroke(width = 3.dp, color = colours.primary) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            picture?.invoke()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (over != null) {
                    Text(
                        text = over,
                        style = MaterialTheme.typography.labelMedium,
                        color = colours.primary,
                    )
                }
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (text != null) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colours.onSurfaceVariant,
                    )
                }
                if (pips != null) Pips(count = pips.first, most = pips.second)
                if (tag != null) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelMedium,
                        color = colours.primary,
                    )
                }
            }
            trailing?.invoke()
        }
    }
}
