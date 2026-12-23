package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.board_description
import com.eyther.lumbridge.games.quietcolours.presentation.board.PaintingBoardState
import com.eyther.lumbridge.games.quietcolours.presentation.board.paintingGestures
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.drawBoard
import com.eyther.lumbridge.games.quietcolours.presentation.theme.DeskColor
import org.jetbrains.compose.resources.stringResource

/** The picture under the fingers. It takes touches only while there is something to colour. */
@Composable
internal fun PaintingBoard(
    board: PaintingBoardState,
    title: String,
    numberCount: Int,
    chosen: Int?,
    onOtherNumber: (number: Int) -> Unit,
    onNumberHeld: (number: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val numbers = remember(measurer, numberCount) {
        val style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        (1..numberCount).map { measurer.measure(text = it.toString(), style = style) }
    }
    val otherNumber by rememberUpdatedState(onOtherNumber)
    val numberHeld by rememberUpdatedState(onNumberHeld)
    val description = stringResource(Res.string.board_description, title)
    Canvas(
        modifier = modifier
            .background(DeskColor)
            .semantics { contentDescription = description }
            .pointerInput(board) {
                paintingGestures(
                    board = board,
                    onOther = { piece -> otherNumber(board.sheet.numberOf(piece)) },
                    onHeld = { piece -> numberHeld(board.sheet.numberOf(piece)) },
                )
            },
    ) {
        drawBoard(board = board, numbers = numbers, chosen = chosen)
    }
}
