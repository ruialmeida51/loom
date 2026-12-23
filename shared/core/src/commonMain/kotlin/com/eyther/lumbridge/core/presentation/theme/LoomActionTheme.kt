package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/** Gives the main buttons in [content] their own colour, for a game with a look of its own. */
@Composable
fun LoomActionTheme(action: Color, onAction: Color, content: @Composable () -> Unit) {
    val colors = LocalLoomSemanticColors.current.copy(action = action, onAction = onAction)
    CompositionLocalProvider(LocalLoomSemanticColors provides colors, content = content)
}
