package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowMove
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import com.eyther.lumbridge.features.shopping.presentation.model.blockOf
import com.eyther.lumbridge.features.shopping.presentation.model.inOrderOf
import com.eyther.lumbridge.features.shopping.presentation.model.itemIds
import com.eyther.lumbridge.features.shopping.presentation.model.moveBlock
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val ScrollEdge = 32.dp // Scrolling starts just before the row leaves the screen.
private val ScrollStep = 12.dp
private const val AUTO_SCROLL_FRAMES = 8f // Close an overshoot over a few frames, not at once.

/**
 * A drag in progress over the checklist. It only previews the new order; the feature ViewModel
 * owns the saved one and receives it once, when the row is let go.
 */
@Stable
internal class ShoppingReorderState(
    private val listState: LazyListState,
    private val scope: CoroutineScope,
    private val scrollEdge: Float,
    private val scrollStep: Float,
    private val onReorder: (itemIds: List<String>) -> Unit,
) {
    var heldKeys: Set<String> by mutableStateOf(emptySet())
        private set

    var dragOffset: Float by mutableFloatStateOf(0f)
        private set

    val active: Boolean
        get() = heldKeys.isNotEmpty()

    private var preview: ImmutableList<ShoppingRowUi>? by mutableStateOf(null)
    private var heldId: String? by mutableStateOf(null)
    private var savedOrder: List<String> = emptyList()
    private var settling: Job? = null

    /** [rows] in the previewed order. */
    fun arrange(rows: ImmutableList<ShoppingRowUi>): ImmutableList<ShoppingRowUi> =
        preview?.let { rows.inOrderOf(order = it) } ?: rows

    /** Starting a drag saves the line being typed, so rows come and go while one is held. */
    fun onRowsChanged(rows: ImmutableList<ShoppingRowUi>) {
        if (preview == null) return
        savedOrder = rows.itemIds()
        val arranged = arrange(rows = rows)
        preview = arranged
        val itemId = heldId ?: return
        val block = arranged.blockOf(itemId = itemId)
        if (block == null) reset() else heldKeys = arranged.slice(block).map { it.key }.toSet()
    }

    fun onStart(rows: ImmutableList<ShoppingRowUi>, itemId: String) {
        val block = rows.blockOf(itemId = itemId) ?: return
        settling?.cancel()
        savedOrder = rows.itemIds()
        preview = rows
        heldId = itemId
        heldKeys = rows.slice(block).map { it.key }.toSet()
        dragOffset = 0f
    }

    fun onDrag(amount: Float) {
        if (heldId == null) return
        dragOffset += amount
        swapPassedBlocks()
    }

    fun onFinish() {
        if (heldId == null) return
        heldId = null
        val after = preview.orEmpty().itemIds()
        if (after != savedOrder) onReorder(after)
        settle()
    }

    fun onCancel() {
        if (heldId == null) return
        heldId = null
        preview = null
        settle()
    }

    /** How far the held rows reach past the comfortable part of the viewport. */
    fun overshoot(): Float {
        if (heldId == null) return 0f
        val layout = listState.layoutInfo
        val held = layout.visibleItemsInfo.filter { it.key in heldKeys }
        if (held.isEmpty()) return 0f
        val above = held.first().offset + dragOffset - layout.viewportStartOffset - scrollEdge
        val below = held.last().end() + dragOffset - layout.viewportEndOffset + scrollEdge
        return when {
            above < 0f && dragOffset <= 0f -> above
            below > 0f && dragOffset >= 0f -> below
            else -> 0f
        }
    }

    suspend fun scrollTowardsEdge() {
        val step = (overshoot() / AUTO_SCROLL_FRAMES).coerceIn(-scrollStep, scrollStep)
        dragOffset += listState.scrollBy(step)
        swapPassedBlocks()
    }

    private fun swapPassedBlocks() {
        val itemId = heldId ?: return
        while (dragOffset != 0f) {
            val down = dragOffset > 0f
            val move = preview?.moveBlock(itemId = itemId, down = down)
            if (move == null) {
                dragOffset = 0f
                return
            }
            val height = heightOf(keys = move.passedKeys)
            if (height == null) {
                jumpPastTallBlock(move = move, down = down)
                return
            }
            if (abs(dragOffset) <= height / 2f) return
            // Otherwise the list keeps its first row in view and jumps when that row moves.
            listState.requestScrollToItem(
                index = listState.firstVisibleItemIndex,
                scrollOffset = listState.firstVisibleItemScrollOffset,
            )
            preview = move.rows
            dragOffset += if (down) -height else height
        }
    }

    /**
     * A group taller than the screen is never in view as a whole. The list jumps to its far side
     * instead, with the held rows still under the finger, before their own place scrolls away.
     */
    private fun jumpPastTallBlock(move: ShoppingRowMove, down: Boolean) {
        val layout = listState.layoutInfo
        val viewportHeight = layout.viewportEndOffset - layout.viewportStartOffset
        if (abs(dragOffset) <= viewportHeight / 2f) return
        val held = layout.visibleItemsInfo.firstOrNull { it.key in heldKeys } ?: return
        val passed = if (down) move.passedKeys.size else -move.passedKeys.size
        listState.requestScrollToItem(
            index = held.index + passed,
            scrollOffset = -(held.offset + dragOffset).roundToInt(),
        )
        preview = move.rows
        dragOffset = 0f
    }

    private fun heightOf(keys: Set<String>): Float? {
        val visible = listState.layoutInfo.visibleItemsInfo.filter { it.key in keys }
        return if (visible.size == keys.size) visible.sumOf { it.size }.toFloat() else null
    }

    private fun settle() {
        settling = scope.launch {
            animate(initialValue = dragOffset, targetValue = 0f) { value, _ -> dragOffset = value }
            reset()
        }
    }

    private fun reset() {
        preview = null
        heldId = null
        heldKeys = emptySet()
        dragOffset = 0f
    }

    private fun LazyListItemInfo.end(): Int = offset + size
}

@Composable
internal fun rememberShoppingReorderState(
    listState: LazyListState,
    onReorder: (itemIds: List<String>) -> Unit,
): ShoppingReorderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val reordered by rememberUpdatedState(onReorder)
    val state = remember(listState, scope, density) {
        ShoppingReorderState(
            listState = listState,
            scope = scope,
            scrollEdge = with(density) { ScrollEdge.toPx() },
            scrollStep = with(density) { ScrollStep.toPx() },
            onReorder = { itemIds -> reordered(itemIds) },
        )
    }
    val atEdge by remember(state) { derivedStateOf { state.overshoot() != 0f } }
    LaunchedEffect(state, atEdge) {
        while (atEdge) {
            withFrameNanos {}
            state.scrollTowardsEdge()
        }
    }
    return state
}
