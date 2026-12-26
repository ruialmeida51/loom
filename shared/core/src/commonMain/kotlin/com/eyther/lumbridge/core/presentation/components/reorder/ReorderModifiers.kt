package com.eyther.lumbridge.core.presentation.components.reorder

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.move_earlier
import com.eyther.lumbridge.core.generated.resources.move_later
import org.jetbrains.compose.resources.stringResource

const val HELD_ITEM_TILT = -1f
val HeldItemElevation = 8.dp

/** Scrolls what is being reordered. It moves by itself while an item is held at its edge. */
fun Modifier.reorderScroll(state: ReorderState): Modifier {
    val placed = onPlaced { state.viewport = it }
    return if (state.orientation == Orientation.Horizontal)
        placed.horizontalScroll(state.scrollState)
    else placed.verticalScroll(state.scrollState)
}

/** The held item follows the finger above the others, which slide out of the way. */
@Composable
fun Modifier.reorderItem(state: ReorderState, id: String, shape: Shape): Modifier {
    val held = state.heldId == id
    val placed = onPlaced { state.onPlaced(id = id, coordinates = it) }
        .zIndex(if (held) 1f else 0f)
        .graphicsLayer {
            val offset = if (held) state.dragOffset else state.slideOf(id = id)
            if (state.orientation == Orientation.Horizontal) translationX = offset
            else translationY = offset
            rotationZ = if (held) HELD_ITEM_TILT else 0f
        }
    if (!held) return placed
    return placed
        .shadow(elevation = HeldItemElevation, shape = shape)
        .background(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = shape)
}

/** Hold the item to pick it up, then drag. A tap and a scroll that start on it work as before. */
@Composable
fun Modifier.holdToReorder(state: ReorderState, id: String): Modifier {
    val haptics = LocalHapticFeedback.current
    return this
        .reorderActions(state = state, id = id)
        .pointerInput(state, id) {
            try {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        state.onStart(id = id)
                    },
                    onDragEnd = state::onFinish,
                    onDragCancel = state::onCancel,
                    onDrag = { change, amount ->
                        change.consume()
                        state.onDrag(
                            amount = if (state.orientation == Orientation.Horizontal) amount.x
                            else amount.y,
                        )
                    },
                )
            } finally {
                // An item that goes away mid-drag ends without a callback.
                if (state.heldId == id) state.onCancel()
            }
        }
}

/** The moves a drag makes, for people who do not drag. */
@Composable
internal fun Modifier.reorderActions(
    state: ReorderState,
    id: String,
    enabled: Boolean = true,
): Modifier {
    val earlier = stringResource(Res.string.move_earlier)
    val later = stringResource(Res.string.move_later)
    return semantics {
        customActions = listOf(earlier to false, later to true)
            .filter { (_, isLater) -> enabled && state.canMove(id = id, later = isLater) }
            .map { (label, isLater) ->
                CustomAccessibilityAction(label) {
                    state.moveOneStep(id = id, later = isLater)
                    true
                }
            }
    }
}
