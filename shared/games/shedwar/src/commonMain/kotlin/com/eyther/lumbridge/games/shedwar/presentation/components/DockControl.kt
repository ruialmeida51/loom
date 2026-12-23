package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private const val OFF_ALPHA = 0.5f

/**
 * A square control under the garden.
 *
 * @param label is all a screen reader has.
 * @param part of the control that is filled from the left, for something that takes time.
 * @param lit it can be used right now.
 */
@Composable
internal fun DockControl(
    label: String,
    lit: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    part: Float = 0f,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val filling = LoomColors.tone(LoomTone.BUTTER).container
    Surface(
        modifier = modifier.semantics { contentDescription = label },
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = if (accent) LoomColors.action else MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = if (accent) LoomColors.onAction else MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .drawBehind {
                    drawRect(
                        color = filling,
                        size = Size(width = size.width * part, height = size.height),
                    )
                }
                .alpha(if (lit) 1f else OFF_ALPHA)
                .padding(LoomSpacing.extraSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content,
        )
    }
}
