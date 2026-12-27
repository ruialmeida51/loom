package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/**
 * The name of a group within a page, such as a day in Plan. Leave [LoomSpacing.small] between it
 * and its card. [action] is one thing to do about the whole group, such as emptying the basket.
 */
@Composable
fun GroupHeading(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    action: String? = null,
    actionEnabled: Boolean = true,
    actionTag: String = "heading_action",
    onAction: () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f).semantics { heading() },
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontSize = HeadingTextSize,
            color = color,
        )
        if (action != null)
            HeaderLink(
                modifier = Modifier.takingNoHeight().testTag(actionTag),
                text = action,
                enabled = actionEnabled,
                onClick = onAction,
            )
    }
}

/** Keeps a link's whole touch target without pushing the heading away from its card. */
private fun Modifier.takingNoHeight(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(width = placeable.width, height = 0) {
        placeable.placeRelative(x = 0, y = -placeable.height / 2)
    }
}

private val HeadingTextSize = 17.sp
