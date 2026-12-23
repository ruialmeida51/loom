package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.item_move_down
import com.eyther.lumbridge.features.shopping.generated.resources.item_move_up
import com.eyther.lumbridge.features.shopping.generated.resources.item_reorder
import org.jetbrains.compose.resources.stringResource

// The checkbox's own touch padding follows, so the handle stays narrow without crowding it.
internal val ShoppingHandleWidth = 32.dp
private val HandleGlyphSize = 20.dp

/** The dots at the start of a row: drag to reorder, or use the accessibility actions. */
@Composable
internal fun ShoppingReorderHandle(
    itemId: String,
    name: String,
    enabled: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onStart: () -> Unit,
    onDrag: (amount: Float) -> Unit,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val start by rememberUpdatedState(onStart)
    val drag by rememberUpdatedState(onDrag)
    val finish by rememberUpdatedState(onFinish)
    val cancel by rememberUpdatedState(onCancel)
    val label = stringResource(Res.string.item_reorder, name)
    val upLabel = stringResource(Res.string.item_move_up)
    val downLabel = stringResource(Res.string.item_move_down)
    Box(
        modifier = modifier
            .width(ShoppingHandleWidth)
            .heightIn(min = ShoppingRowHeight)
            .fillMaxHeight()
            .semantics {
                contentDescription = label
                customActions = buildList {
                    if (enabled && canMoveUp)
                        add(
                            CustomAccessibilityAction(upLabel) {
                                onMoveUp()
                                true
                            },
                        )
                    if (enabled && canMoveDown)
                        add(
                            CustomAccessibilityAction(downLabel) {
                                onMoveDown()
                                true
                            },
                        )
                }
            }
            .pointerInput(itemId, enabled) {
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
