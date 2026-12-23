package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * The colours of a [DarkPage], which is dark whatever the app looks like.
 *
 * @param card lies on [ground], and [raised] lies on a card.
 * @param accent marks what is chosen, and fills the main button unless [button] does.
 */
data class DarkPalette(
    val ground: Color,
    val card: Color,
    val raised: Color,
    val accent: Color,
    val onAccent: Color,
    val button: Color = accent,
    val onButton: Color = onAccent,
)
