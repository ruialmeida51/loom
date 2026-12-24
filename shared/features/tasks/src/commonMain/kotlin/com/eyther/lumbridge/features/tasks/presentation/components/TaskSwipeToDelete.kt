package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.cardSegmentShape
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_delete_action
import org.jetbrains.compose.resources.stringResource

// Far enough that scrolling or a careless brush never deletes.
private const val DELETE_FRACTION = 0.4f

/**
 * One row of a joined card that is pulled aside to delete it. The card stays where it is; only
 * [content] moves, and the red it uncovers names what letting go will do. Screen readers use the
 * row's menu instead.
 */
@Composable
internal fun TaskSwipeToDelete(
    enabled: Boolean,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val swipe = remember { TaskSwipeState(scope = scope) }
    val haptics = LocalHapticFeedback.current
    val delete by rememberUpdatedState(onDelete)
    val towardsStart = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    val deleteColor = LoomColors.destructiveAction
    LaunchedEffect(enabled) { if (!enabled) swipe.onCancel() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last, gap = gap)
            .drawBehind {
                drawUncovered(
                    color = deleteColor,
                    width = swipe.distance,
                    first = first,
                    last = last,
                    gap = gap,
                )
            }
            .clip(cardSegmentShape(first = first, last = last))
            .pointerInput(enabled, towardsStart) {
                if (!enabled) return@pointerInput
                val threshold = size.width * DELETE_FRACTION
                detectHorizontalDragGestures(
                    onDragStart = { swipe.onStart() },
                    onHorizontalDrag = { change, amount ->
                        change.consume()
                        val wasPast = swipe.distance >= threshold
                        swipe.onDrag(
                            amount = amount * towardsStart,
                            width = size.width.toFloat(),
                        )
                        if (!wasPast && swipe.distance >= threshold)
                            haptics.performHapticFeedback(
                                HapticFeedbackType.GestureThresholdActivate,
                            )
                    },
                    onDragCancel = swipe::onCancel,
                    onDragEnd = {
                        swipe.onFinish(
                            threshold = threshold,
                            width = size.width.toFloat(),
                            onDelete = { delete() },
                        )
                    },
                )
            },
    ) {
        Text(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .graphicsLayer {
                    // Follows the row's trailing edge in, so it is never cut by the row itself.
                    val rowWidth = size.width
                    translationX = -towardsStart * (rowWidth - swipe.distance)
                    alpha = if (swipe.distance > 0f) 1f else 0f
                }
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.section)
                .clearAndSetSemantics {},
            text = stringResource(Res.string.task_delete_action),
            style = MaterialTheme.typography.labelLarge,
            color = LoomColors.onAction,
            maxLines = 1,
        )
        Box(Modifier.graphicsLayer { translationX = towardsStart * swipe.distance }) { content() }
    }
}

/** Fills the uncovered end of the row, half way into the seams it shares with its neighbours. */
private fun DrawScope.drawUncovered(
    color: Color,
    width: Float,
    first: Boolean,
    last: Boolean,
    gap: Dp,
) {
    if (width == 0f) return
    val top = if (first) 0f else -gap.toPx() / 2
    val bottom = size.height + if (last) 0f else gap.toPx() / 2
    val row = Size(width = size.width, height = bottom - top)
    val outline = cardSegmentShape(first = first, last = last).createOutline(
        size = row,
        layoutDirection = layoutDirection,
        density = this,
    )
    val start = if (layoutDirection == LayoutDirection.Rtl) 0f else size.width - width
    translate(top = top) {
        clipPath(Path().apply { addOutline(outline) }) {
            drawRect(
                color = color,
                topLeft = Offset(x = start, y = 0f),
                size = row.copy(width = width),
            )
        }
    }
}
