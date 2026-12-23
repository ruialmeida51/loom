package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/** For a place that is dark by nature, such as a game that plays at night. */
@Composable
fun DarkPage(palette: DarkPalette, content: @Composable () -> Unit) {
    DarkBars()
    val colours = LoomDarkColorScheme.copy(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        background = palette.ground,
        surface = palette.ground,
        surfaceContainerLow = palette.card,
        surfaceContainer = palette.card,
        surfaceContainerHigh = palette.raised,
        surfaceVariant = palette.raised,
        secondaryContainer = palette.raised,
        outlineVariant = palette.raised,
    )
    CompositionLocalProvider(
        LocalLoomSemanticColors provides LoomDarkSemanticColors.copy(
            action = palette.button,
            onAction = palette.onButton,
        ),
        LocalContentColor provides colours.onSurface,
    ) {
        MaterialTheme(colorScheme = colours, content = content)
    }
}
