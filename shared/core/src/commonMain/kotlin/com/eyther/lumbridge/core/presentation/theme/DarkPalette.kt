package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * The colours of a [DarkPage], which is dark whatever the app looks like.
 *
 * @param card lies on [ground], and [raised] lies on a card.
 * @param accent fills the main button.
 */
data class DarkPalette(
    val ground: Color,
    val card: Color,
    val raised: Color,
    val accent: Color,
    val onAccent: Color,
)
