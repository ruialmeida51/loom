package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform

/** Draws in board units like a [GameBoard], for a page or a card where nothing is played. */
@Composable
fun BoardPicture(
    playArea: PlayArea,
    modifier: Modifier = Modifier,
    margins: BoardMargins = BoardMargins(),
    draw: DrawScope.(area: Rect) -> Unit,
) {
    Canvas(modifier.clipToBounds()) {
        val frame = boardFrame(screen = size, playArea = playArea, margins = margins)
        withTransform(transformBlock = frame::place) { draw(frame.area) }
    }
}
