package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.text

private const val OFF_ALPHA = 0.45f

/**
 * One thing to pick or to read about in the house.
 *
 * @param picture is left out when the words are enough.
 * @param tag a small coloured line under the text.
 * @param end a price or a state, on the right.
 * @param onClick null for a row that is only read.
 */
@Composable
internal fun HouseRow(
    name: String,
    text: String,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    tag: String? = null,
    tagColour: Color = Color.Unspecified,
    end: String? = null,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val edge = if (selected) {
        Modifier.border(
            width = 2.dp,
            color = MaterialTheme.colorScheme.primary,
            shape = MaterialTheme.shapes.large,
        )
    } else {
        Modifier
    }
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            picture?.invoke()
            Column(Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (tag != null) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelMedium,
                        color = tagColour,
                    )
                }
            }
            if (end != null) {
                Text(
                    text = end,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
    val faded = modifier.alpha(if (enabled) 1f else OFF_ALPHA).then(edge)
    if (onClick == null) {
        LoomCard(modifier = faded, contentPadding = PaddingValues()) { content() }
    } else {
        Surface(
            modifier = faded.semantics { this.selected = selected },
            onClick = onClick,
            enabled = enabled,
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface,
            content = content,
        )
    }
}
