package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.toSize

@Composable
internal fun Modifier.boardTouch(
    touch: BoardTouch?,
    onTouched: () -> Unit,
    frame: Density.(screen: Size) -> BoardFrame,
): Modifier {
    val current by rememberUpdatedState(touch)
    if (touch == null) return this
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            val placed = frame(size.toSize())
            current?.onDown(placed.toBoard(down.position))
            onTouched()
            val lifted = follow(
                finger = down.id,
                frame = placed,
                onMove = { at ->
                    current?.onMove(at)
                    onTouched()
                },
                onUp = { at -> current?.onUp(at) },
            )
            if (!lifted) current?.onCancel()
            onTouched()
        }
    }
}

private suspend fun AwaitPointerEventScope.follow(
    finger: PointerId,
    frame: BoardFrame,
    onMove: (at: Offset) -> Unit,
    onUp: (at: Offset) -> Unit,
): Boolean {
    while (true) {
        val change = awaitPointerEvent().changes.firstOrNull { it.id == finger } ?: return false
        if (change.isConsumed) return false
        val at = frame.toBoard(change.position)
        change.consume()
        if (change.changedToUpIgnoreConsumed()) {
            onUp(at)
            return true
        }
        onMove(at)
    }
}
