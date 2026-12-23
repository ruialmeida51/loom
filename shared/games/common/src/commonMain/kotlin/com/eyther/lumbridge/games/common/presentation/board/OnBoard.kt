package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt

/**
 * Puts one ordinary control over a [GameBoard] or a [BoardPicture], with its middle at [at].
 *
 * @param playArea is the board's own, as are [margins].
 */
@Composable
fun OnBoard(
    at: Offset,
    playArea: PlayArea,
    margins: BoardMargins = BoardMargins(),
    content: @Composable () -> Unit,
) {
    Layout(modifier = Modifier.fillMaxSize(), content = content) { measurables, constraints ->
        val screen = IntSize(width = constraints.maxWidth, height = constraints.maxHeight)
        val frame = boardFrame(screen = screen.toSize(), playArea = playArea, margins = margins)
        val middle = frame.toScreen(at)
        val placeables = measurables.map { measurable ->
            measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        }
        layout(width = screen.width, height = screen.height) {
            for (placeable in placeables) {
                placeable.place(
                    x = (middle.x - placeable.width / 2f).roundToInt(),
                    y = (middle.y - placeable.height / 2f).roundToInt(),
                )
            }
        }
    }
}
