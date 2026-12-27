package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt

/**
 * Follows a finger to the side, and comes down where it is let go.
 *
 * @param onDropped how many places further it was let go, which is below 0 to the left.
 */
@Composable
internal fun Modifier.draggedAlong(onDropped: (places: Int) -> Unit): Modifier {
    val dropped by rememberUpdatedState(onDropped)
    var across by remember { mutableFloatStateOf(0f) }
    return zIndex(if (across == 0f) 0f else 1f)
        .graphicsLayer { translationX = across }
        .pointerInput(Unit) {
            detectHorizontalDragGestures(
                onDragEnd = {
                    val places = (across / size.width).roundToInt()
                    across = 0f
                    if (places != 0) dropped(places)
                },
                onDragCancel = { across = 0f },
                onHorizontalDrag = { _, amount -> across += amount },
            )
        }
}
