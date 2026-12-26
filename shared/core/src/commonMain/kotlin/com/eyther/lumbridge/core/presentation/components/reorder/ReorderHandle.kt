package com.eyther.lumbridge.core.presentation.components.reorder

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.reorder_item
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import org.jetbrains.compose.resources.stringResource

private val HandleTouchSize = 48.dp
private val HandleRowWidth = 36.dp // The touch area reaches into the empty start of the row.
private val HandleGlyphSize = 20.dp

/**
 * The dots at the start of a row that drag it up or down. The caller sizes it and says what else
 * the row can do about its place, for people who do not drag.
 */
@Composable
fun ReorderHandle(
    id: String,
    enabled: Boolean,
    onStart: () -> Unit,
    onDrag: (amount: Float) -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val start by rememberUpdatedState(onStart)
    val drag by rememberUpdatedState(onDrag)
    val finish by rememberUpdatedState(onFinish)
    val cancel by rememberUpdatedState(onCancel)
    Box(
        modifier = modifier.pointerInput(id, enabled) {
            if (!enabled) return@pointerInput
            var dragging = false
            try {
                detectVerticalDragGestures(
                    onDragStart = {
                        dragging = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        start()
                    },
                    onDragEnd = {
                        dragging = false
                        finish()
                    },
                    onDragCancel = {
                        dragging = false
                        cancel()
                    },
                    onVerticalDrag = { change, amount ->
                        change.consume()
                        drag(amount)
                    },
                )
            } finally {
                // A row that leaves the screen or is disabled mid-drag ends without a callback.
                if (dragging) cancel()
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        LoomIcon(
            modifier = Modifier.size(HandleGlyphSize),
            glyph = Glyph.GRIP,
            tint = MaterialTheme.colorScheme.outline,
            decorative = true,
        )
    }
}

/** The handle of a row in a [ReorderState]. [name] is what a screen reader calls the row. */
@Composable
fun ReorderHandle(
    state: ReorderState,
    id: String,
    name: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(Res.string.reorder_item, name)
    ReorderHandle(
        modifier = modifier
            .zIndex(1f)
            .width(HandleRowWidth)
            .wrapContentWidth(align = Alignment.Start, unbounded = true)
            .size(HandleTouchSize)
            .semantics { contentDescription = label }
            .reorderActions(state = state, id = id, enabled = enabled),
        id = id,
        enabled = enabled,
        onStart = { state.onStart(id = id) },
        onDrag = state::onDrag,
        onFinish = state::onFinish,
        onCancel = state::onCancel,
    )
}
