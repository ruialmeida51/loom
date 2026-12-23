package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PictureSize = 52.dp
private val RowShape = RoundedCornerShape(22.dp)
private const val CLOSED_ALPHA = 0.5f

/**
 * One line of a game's menus.
 *
 * @param onClick null when there is nothing to open, such as a score.
 * @param end the short word at the far side, such as a price.
 * @param marked draws a ring around it, for something just done or being worn.
 */
@Composable
fun GameRow(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    end: String? = null,
    marked: Boolean = false,
    picture: (@Composable (modifier: Modifier) -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else CLOSED_ALPHA)
            .clip(RowShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .then(
                if (marked) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RowShape,
                    )
                } else {
                    Modifier
                },
            )
            .then(
                if (onClick == null) {
                    Modifier.semantics(mergeDescendants = true) {}
                } else {
                    Modifier.clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClick = onClick,
                    )
                },
            )
            .padding(horizontal = LoomSpacing.content, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        picture?.invoke(Modifier.size(PictureSize))
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (end != null) Text(text = end, style = MaterialTheme.typography.titleSmall)
    }
}
