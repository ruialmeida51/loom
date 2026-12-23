package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

/** Gives Loom's main buttons another colour, for a place with a look of its own such as a game. */
@Composable
fun ActionColours(action: Color, onAction: Color, content: @Composable () -> Unit) {
    val colours = LocalLoomSemanticColors.current.copy(action = action, onAction = onAction)
    CompositionLocalProvider(LocalLoomSemanticColors provides colours, content = content)
}
