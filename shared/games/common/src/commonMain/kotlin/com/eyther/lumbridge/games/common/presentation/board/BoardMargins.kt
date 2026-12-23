package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What floats over the ends of a board, the edges of the phone included. */
data class BoardMargins(val above: Dp = 0.dp, val below: Dp = 0.dp)

internal fun Density.boardFrame(
    screen: Size,
    playArea: PlayArea,
    margins: BoardMargins,
): BoardFrame = BoardFrame(
    screen = screen,
    playArea = playArea,
    above = margins.above.toPx(),
    below = margins.below.toPx(),
)
