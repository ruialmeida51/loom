package com.eyther.lumbridge.games.quietcolours.presentation.drawing

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain
import com.eyther.lumbridge.games.quietcolours.presentation.board.BoardMotion
import com.eyther.lumbridge.games.quietcolours.presentation.board.BoardPicture
import com.eyther.lumbridge.games.quietcolours.presentation.board.PaintingBoardState
import com.eyther.lumbridge.games.quietcolours.presentation.board.easeOut
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin

/**
 * One frame of the board.
 *
 * @param numbers Every number, measured once.
 * @param chosen The number in hand, which stands out from the others.
 */
internal fun DrawScope.drawBoard(
    board: PaintingBoardState,
    numbers: List<TextLayoutResult>,
    chosen: Int?,
) {
    if (board.revision < 0) return // Read here, so a piece that settles draws a new frame.
    val view = board.view
    val scale = board.scale()
    withTransform({
        translate(left = view.x, top = view.y)
        scale(scale = scale, pivot = Offset.Zero)
    }) {
        drawRect(
            color = Color.White,
            size = Size(PictureDomain.WIDTH.toFloat(), PictureDomain.HEIGHT.toFloat()),
        )
    }
    board.whole?.let { drawKept(picture = it, board = board) }
    board.close?.let { drawKept(picture = it, board = board) }
    withTransform({
        translate(left = view.x, top = view.y)
        scale(scale = scale, pivot = Offset.Zero)
    }) {
        board.spreads.forEach { drawSpread(spread = it, board = board) }
    }
    drawNumbers(board = board, numbers = numbers, chosen = chosen)
    board.ring?.let { drawRing(ring = it, board = board) }
}

private fun DrawScope.drawKept(picture: BoardPicture, board: PaintingBoardState) {
    val view = board.view
    val change = view.zoom / picture.view.zoom
    translate(
        left = view.x - picture.view.x * change,
        top = view.y - picture.view.y * change,
    ) {
        scale(scale = change, pivot = Offset.Zero) { drawImage(picture.image) }
    }
}

// The colour goes under whatever lies on top of its piece, so those are cut out of it.
private fun DrawScope.drawSpread(spread: BoardMotion.Spread, board: PaintingBoardState) {
    val sheet = board.sheet
    val box = sheet.spots[spread.piece].box()
    val share = easeOut(board.share(startedAt = spread.startedAt, lasts = spread.seconds))
    drawIntoCanvas { it.saveLayer(box, Paint()) }
    clipPath(sheet.outlines[spread.piece]) {
        drawCircle(
            color = sheet.colourOf(spread.piece),
            radius = spread.reach * share,
            center = Offset(x = spread.x, y = spread.y),
        )
    }
    for (piece in spread.piece + 1..sheet.spots.lastIndex) {
        val spot = sheet.spots[piece]
        val covers = spot.radius > 0f && spot.box().overlaps(box)
        if (covers) {
            drawPath(sheet.outlines[piece], color = Color.Black, blendMode = BlendMode.Clear)
        }
    }
    drawIntoCanvas { it.restore() }
}

private fun DrawScope.drawNumbers(
    board: PaintingBoardState,
    numbers: List<TextLayoutResult>,
    chosen: Int?,
) {
    val scale = board.scale()
    board.sheet.colourable.forEach { piece ->
        val spot = board.sheet.spots[piece]
        val room = spot.radius * scale
        val at = Offset(x = board.view.x + spot.x * scale, y = board.view.y + spot.y * scale)
        val visible = room > SMALLEST_ROOM.toPx() &&
            at.x in -room..size.width + room &&
            at.y in -room..size.height + room
        if (!visible || board.isPainted(piece)) return@forEach
        val number = board.sheet.numberOf(piece)
        val text = numbers[number - 1]
        // Fills most of the space it has, up to a size that is easy to read.
        val height = min(room * TEXT_SHARE, LARGEST_TEXT.toPx())
        withTransform({
            translate(left = at.x - text.size.width / 2f, top = at.y - text.size.height / 2f)
            scale(
                scale = height / text.size.height,
                pivot = Offset(x = text.size.width / 2f, y = text.size.height / 2f),
            )
        }) {
            drawText(text, color = if (number == chosen) ChosenInk else OtherInk)
        }
    }
}

private fun DrawScope.drawRing(ring: BoardMotion.Ring, board: PaintingBoardState) {
    val share = board.share(startedAt = ring.startedAt, lasts = PaintingBoardState.RING_SECONDS)
    val spot: PieceSpotDomain = board.sheet.spots[ring.piece]
    val pulse = (sin(share * RING_PULSES * 2 * PI) + 1) / 2
    val room = maxOf(spot.radius * board.scale(), SMALLEST_RING.toPx())
    drawCircle(
        color = RingInk.copy(alpha = min(1f, (1 - share) * 2)),
        radius = room + (RING_GAP * pulse.toFloat()).toPx() + RING_GAP.toPx(),
        center = Offset(
            x = board.view.x + spot.x * board.scale(),
            y = board.view.y + spot.y * board.scale(),
        ),
        style = Stroke(width = RING_WIDTH.toPx()),
    )
}

private const val TEXT_SHARE = 1.5f
private const val RING_PULSES = 4
private val SMALLEST_ROOM = 4.5.dp
private val LARGEST_TEXT = 26.dp
private val SMALLEST_RING = 10.dp
private val RING_GAP = 6.dp
private val RING_WIDTH = 3.dp
private val ChosenInk = Color(0xFF1B1A17)
private val OtherInk = Color(0xFF8A8475)
private val RingInk = Color(0xFFD7532F)
