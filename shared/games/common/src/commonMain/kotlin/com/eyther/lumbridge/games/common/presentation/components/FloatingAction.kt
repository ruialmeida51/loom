package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private const val SPENT_ALPHA = 0.5f

/** A [FloatingControl] with a word instead of an icon. */
@Composable
fun FloatingAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    main: Boolean = false,
) {
    val colours = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .heightIn(min = FloatingControlSize)
            .alpha(if (enabled) 1f else SPENT_ALPHA),
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (main) colours.primary else colours.surfaceContainerLow,
        contentColor = if (main) colours.onPrimary else colours.onSurface,
        shadowElevation = 3.dp,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = LoomSpacing.content),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}
