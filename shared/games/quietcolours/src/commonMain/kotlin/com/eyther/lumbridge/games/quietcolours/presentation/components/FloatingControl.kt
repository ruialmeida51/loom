package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal val FloatingControlSize = 44.dp
private const val FLOATING_ALPHA = 0.94f

/** A pill over the picture. The picture shows through it a little. */
@Composable
internal fun FloatingSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = FLOATING_ALPHA),
        shadowElevation = 3.dp,
        content = content,
    )
}

/** A round button over the picture. [label] is all a screen reader has. */
@Composable
internal fun FloatingControl(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .size(FloatingControlSize)
            .semantics { contentDescription = label },
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = FLOATING_ALPHA),
        shadowElevation = 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) { icon() }
    }
}
