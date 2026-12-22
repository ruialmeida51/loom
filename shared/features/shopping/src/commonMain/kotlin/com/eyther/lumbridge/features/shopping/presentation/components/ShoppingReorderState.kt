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
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import com.eyther.lumbridge.features.shopping.presentation.model.blockOf
import com.eyther.lumbridge.features.shopping.presentation.model.itemIds
import com.eyther.lumbridge.features.shopping.presentation.model.moveBlock
import kotlin.math.abs
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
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

    var offset: Float by mutableFloatStateOf(0f)
        private set

    val active: Boolean
        get() = heldKeys.isNotEmpty()

    private var preview: ImmutableList<ShoppingRowUi>? by mutableStateOf(null)
    private var heldId: String? by mutableStateOf(null)
    private var before: List<String> = emptyList()
    private var settling: Job? = null

    /** [rows] in the previewed order; rows added or removed meanwhile end the preview. */
    fun arrange(rows: ImmutableList<ShoppingRowUi>): ImmutableList<ShoppingRowUi> {
        val order = preview ?: return rows
        val current = rows.associateBy { it.key }
        val arranged = order.mapNotNull { current[it.key] }
        return if (arranged.size == rows.size) arranged.toImmutableList() else rows
    }

    fun onRowsChanged(rows: ImmutableList<ShoppingRowUi>) {
        if (preview != null && preview.orEmpty().map { it.key }.toSet() != rows.keys()) reset()
    }

    fun onStart(rows: ImmutableList<ShoppingRowUi>, itemId: String) {
        val block = rows.blockOf(itemId = itemId) ?: return
        settling?.cancel()
        before = rows.itemIds()
        preview = rows
        heldId = itemId
        heldKeys = rows.slice(block).map { it.key }.toSet()
        offset = 0f
    }

    fun onDrag(amount: Float) {
        if (heldId == null) return
        offset += amount
        swapPassedBlocks()
    }

    fun onFinish() {
        if (heldId == null) return
        heldId = null
        val after = preview.orEmpty().itemIds()
        if (after != before) onReorder(after)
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
        val above = held.first().offset + offset - layout.viewportStartOffset - scrollEdge
        val below = held.last().end() + offset - layout.viewportEndOffset + scrollEdge
        return when {
            above < 0f && offset <= 0f -> above
            below > 0f && offset >= 0f -> below
            else -> 0f
        }
    }

    suspend fun scrollTowardsEdge() {
        val step = (overshoot() / AUTO_SCROLL_FRAMES).coerceIn(-scrollStep, scrollStep)
        offset += listState.scrollBy(step)
        swapPassedBlocks()
    }

    private fun swapPassedBlocks() {
        val itemId = heldId ?: return
        while (offset != 0f) {
            val down = offset > 0f
            val move = preview?.moveBlock(itemId = itemId, down = down)
            if (move == null) {
                offset = 0f
                return
            }
            val height = heightOf(keys = move.passedKeys) ?: return
            if (abs(offset) <= height / 2f) return
            // Otherwise the list keeps its first row in view and jumps when that row moves.
            listState.requestScrollToItem(
                index = listState.firstVisibleItemIndex,
                scrollOffset = listState.firstVisibleItemScrollOffset,
            )
            preview = move.rows
            offset += if (down) -height else height
        }
    }

    private fun heightOf(keys: Set<String>): Float? {
        val visible = listState.layoutInfo.visibleItemsInfo.filter { it.key in keys }
        return if (visible.size == keys.size) visible.sumOf { it.size }.toFloat() else null
    }

    private fun settle() {
        settling = scope.launch {
            animate(initialValue = offset, targetValue = 0f) { value, _ -> offset = value }
            reset()
        }
    }

    private fun reset() {
        preview = null
        heldId = null
        heldKeys = emptySet()
        offset = 0f
    }

    private fun LazyListItemInfo.end(): Int = offset + size

    private fun List<ShoppingRowUi>.keys(): Set<String> = map { it.key }.toSet()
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
