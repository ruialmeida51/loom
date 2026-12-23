package com.eyther.lumbridge.games.common.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.eyther.lumbridge.core.presentation.theme.ActionColours
import com.eyther.lumbridge.core.presentation.theme.DarkBars

internal val LocalVeil = staticCompositionLocalOf { Color.Black }

/**
 * Pages in a game's own colours. Loom's components inside follow along.
 *
 * @param dark is used when the app is dark.
 */
@Composable
fun GameTheme(light: GameColours, dark: GameColours, content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val colours = if (scheme.background.luminance() < 0.5f) dark else light
    if (colours.paper.luminance() < 0.5f) DarkBars()
    val gameScheme = scheme.copy(
        background = colours.paper,
        onBackground = colours.ink,
        surface = colours.paper,
        onSurface = colours.ink,
        surfaceContainerLow = colours.card,
        onSurfaceVariant = colours.soft,
        primary = colours.main,
        onPrimary = colours.onMain,
        primaryContainer = colours.quiet,
        onPrimaryContainer = colours.ink,
        outlineVariant = colours.line,
    )
    CompositionLocalProvider(LocalVeil provides colours.veil) {
        ActionColours(action = colours.main, onAction = colours.onMain) {
            MaterialTheme(colorScheme = gameScheme, content = content)
        }
    }
}
