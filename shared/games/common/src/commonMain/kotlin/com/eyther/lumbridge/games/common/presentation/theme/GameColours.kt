package com.eyther.lumbridge.games.common.presentation.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * What the pages of one game are painted with.
 *
 * @param quiet fills softer buttons, and [line] is for edges and empty bars.
 * @param veil goes over a board that is no longer played.
 */
@Immutable
data class GameColours(
    val paper: Color,
    val card: Color,
    val ink: Color,
    val soft: Color,
    val main: Color,
    val onMain: Color,
    val quiet: Color,
    val line: Color,
    val veil: Color,
)
