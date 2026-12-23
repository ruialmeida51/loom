package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.dp

/**
 * One finger on an empty piece of the chosen colour paints, and anywhere else it moves the
 * picture. Two fingers always move and zoom. A double tap zooms in or back out.
 *
 * @param onOther A tap on a piece that wants another colour.
 * @param onHeld A finger resting on such a piece, which picks its colour.
 */
internal suspend fun PointerInputScope.paintingGestures(
    board: PaintingBoardState,
    onOther: (piece: Int) -> Unit,
    onHeld: (piece: Int) -> Unit,
) {
    var lastTap: PointerInputChange? = null
    awaitEachGesture {
        val down = awaitFirstDown()
        val previousTap = lastTap
        lastTap = null
        down.consume()
        board.onPressed()
        val canPaint = board.wantedPieceAt(down.position, PaintingBoardState.TAP_REACH) != null
        when (awaitStart(down = down, patience = if (canPaint) PAINT_WAIT else HOLD_WAIT)) {
            GestureStart.LIFTED -> {
                val second = previousTap != null &&
                    down.uptimeMillis - previousTap.uptimeMillis < DOUBLE_TAP_MILLIS &&
                    (down.position - previousTap.position).getDistance() < DOUBLE_TAP_REACH.toPx()
                when {
                    canPaint -> board.paintAlong(from = down.position, to = down.position)
                    second -> board.onDoubleTapped(at = down.position)
                    else -> {
                        lastTap = down
                        board.openPieceAt(down.position)?.let(onOther)
                    }
                }
                board.onTapped()
            }
            GestureStart.RESTED ->
                if (canPaint) {
                    paint(board = board, from = down.position)
                } else {
                    board.openPieceAt(down.position)?.let(onHeld)
                    move(board)
                }
            GestureStart.MOVED ->
                if (canPaint) paint(board = board, from = down.position) else move(board)
            GestureStart.PINCHED -> move(board)
        }
    }
}

private enum class GestureStart { LIFTED, RESTED, MOVED, PINCHED }

private const val PAINT_WAIT = 120L
private const val HOLD_WAIT = 420L
private const val DOUBLE_TAP_MILLIS = 300L
private val DOUBLE_TAP_REACH = 40.dp

// Waits a moment before the first drop of paint, so a pinch never leaves one behind.
private suspend fun AwaitPointerEventScope.awaitStart(
    down: PointerInputChange,
    patience: Long,
): GestureStart =
    withTimeoutOrNull(patience) {
        var start: GestureStart? = null
        while (start == null) {
            val pressed = awaitPointerEvent().consumed().changes.filter { it.pressed }
            val moved = pressed.firstOrNull()?.let { (it.position - down.position).getDistance() }
            start = when {
                moved == null -> GestureStart.LIFTED
                pressed.size > 1 -> GestureStart.PINCHED
                moved > viewConfiguration.touchSlop -> GestureStart.MOVED
                else -> null
            }
        }
        start
    } ?: GestureStart.RESTED

private suspend fun AwaitPointerEventScope.paint(board: PaintingBoardState, from: Offset) {
    var last = from
    board.paintAlong(from = from, to = from)
    // The finger may be well on its way already, and a fast one lifts far from its last place.
    var event = currentEvent
    while (true) {
        val now = event.changes.first().position
        if (now != last) board.paintAlong(from = last, to = now)
        last = now
        if (event.changes.none { it.pressed }) break
        event = awaitPointerEvent().consumed()
        if (event.changes.count { it.pressed } > 1) return move(board)
    }
    board.onTapped()
}

private suspend fun AwaitPointerEventScope.move(board: PaintingBoardState) {
    var wanted = board.view
    var fingers = 0
    var pivot = Offset.Zero
    val tracker = VelocityTracker()
    do {
        val event = awaitPointerEvent().consumed()
        val pressed = event.changes.count { it.pressed }
        // A finger more or less jumps the middle between them, which is not a movement.
        if (pressed > 0 && pressed != fingers) tracker.resetTracking()
        // Lifting counts too: a finger that stopped first should not send the picture off.
        if (pressed == 0) tracker.addPosition(event.changes.first().uptimeMillis, pivot)
        val moved = pressed > 0 && event.changes.any { it.previousPressed && it.pressed }
        if (moved) {
            pivot = event.calculateCentroid()
            val pan = event.calculatePan()
            wanted = wanted
                .copy(x = wanted.x + pan.x, y = wanted.y + pan.y)
                .zoomedTo(zoom = wanted.zoom * event.calculateZoom(), pivot = pivot)
            tracker.addPosition(event.changes.first().uptimeMillis, pivot)
            board.onDragged(wanted = wanted, pivot = pivot)
        }
        fingers = pressed
    } while (pressed > 0)
    val speed = tracker.calculateVelocity()
    board.onReleased(speed = Offset(x = speed.x, y = speed.y), pivot = pivot)
}

private fun PointerEvent.consumed(): PointerEvent = apply { changes.forEach { it.consume() } }
