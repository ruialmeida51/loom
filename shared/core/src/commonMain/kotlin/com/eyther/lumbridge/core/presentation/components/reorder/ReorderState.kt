package com.eyther.lumbridge.core.presentation.components.reorder

import androidx.compose.animation.core.animate
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.domain.inSavedOrder
import com.eyther.lumbridge.core.domain.movedOneStep
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private val ScrollEdge = 32.dp // Scrolling starts just before the held item leaves the screen.
private val ScrollStep = 12.dp
private const val AUTO_SCROLL_FRAMES = 8f // Close an overshoot over a few frames, not at once.

/**
 * A drag in progress over a short row or column whose items are all laid out. It only previews the
 * new order; the feature ViewModel owns the saved one and receives it once, on letting go. A long
 * lazy list, such as the shopping items, measures its rows another way and keeps its own.
 */
@Stable
class ReorderState internal constructor(
    internal val orientation: Orientation,
    internal val scrollState: ScrollState,
    private val scope: CoroutineScope,
    private val spacing: Float,
    private val scrollEdge: Float,
    private val scrollStep: Float,
    private val onReorder: (ids: List<String>) -> Unit,
) {
    var heldId: String? by mutableStateOf(null)
        private set

    internal var dragOffset: Float by mutableFloatStateOf(0f)
        private set

    // How far the held item has gone on screen since it was picked up. Passing a neighbour or
    // scrolling under it changes dragOffset but not this, so it tells which edge it was taken to.
    internal var travelled: Float by mutableFloatStateOf(0f)
        private set

    internal var viewport: LayoutCoordinates? = null

    // The held item keeps its lift while it settles into its place.
    private var dragging = false
    private var pickedUpAt = 0f
    private var savedIds: List<String> by mutableStateOf(emptyList())
    private var preview: List<String>? by mutableStateOf(null)
    private val places = mutableMapOf<String, LayoutCoordinates>()
    private val slides = mutableStateMapOf<String, Float>()
    private val sliding = mutableMapOf<String, Job>()
    private var settling: Job? = null

    /** [items] in the previewed order. */
    fun <T> arrange(items: List<T>, id: (item: T) -> String): List<T> =
        preview?.let { items.inSavedOrder(order = it, id = id) } ?: items

    /** Whether [id] has a neighbour to change places with. */
    fun canMove(id: String, later: Boolean): Boolean =
        savedIds.movedOneStep(id = id, later = later) != null

    /** The same move as a drag past one neighbour, for people who do not drag. */
    fun moveOneStep(id: String, later: Boolean) {
        savedIds.movedOneStep(id = id, later = later)?.let(onReorder)
    }

    internal fun onIdsChanged(ids: List<String>) {
        savedIds = ids
        val before = preview ?: return
        preview = ids.inSavedOrder(order = before) { it }
        if (heldId !in ids) reset()
    }

    internal fun onPlaced(id: String, coordinates: LayoutCoordinates) {
        places[id] = coordinates
    }

    internal fun slideOf(id: String): Float = slides[id] ?: 0f

    internal fun onStart(id: String) {
        if (id !in savedIds) return
        settling?.cancel()
        preview = savedIds
        heldId = id
        dragOffset = 0f
        travelled = 0f
        pickedUpAt = startOf(id = id)
        dragging = true
    }

    internal fun onDrag(amount: Float) {
        if (!dragging) return
        dragOffset += amount
        travelled += amount
        swapPassedItems()
    }

    internal fun onFinish() {
        if (!dragging) return
        dragging = false
        val after = preview.orEmpty()
        if (after != savedIds) onReorder(after)
        settle()
    }

    internal fun onCancel() {
        if (!dragging) return
        dragging = false
        preview = null
        settle()
    }

    /**
     * How many whole pixels the held item reaches past the comfortable part of the viewport, on the
     * side it was taken to. One that was picked up out there and only trembles reaches nowhere.
     */
    internal fun overshoot(): Float {
        val held = heldId ?: return 0f
        val bounds = viewport ?: return 0f
        val item = places[held] ?: return 0f
        if (!dragging || !bounds.isAttached) return 0f
        val start = pickedUpAt + travelled
        val before = start - scrollEdge
        val after = start + sizeOf(item) - sizeOf(bounds) + scrollEdge
        return when {
            travelled < -scrollStep && before < -1f && scrollState.canScrollBackward -> before
            travelled > scrollStep && after > 1f && scrollState.canScrollForward -> after
            else -> 0f
        }
    }

    internal suspend fun scrollWhileAtEdge() {
        while (overshoot() != 0f) {
            withFrameNanos {}
            scrollTowardsEdge()
        }
    }

    internal suspend fun scrollTowardsEdge() {
        val step = (overshoot() / AUTO_SCROLL_FRAMES).coerceIn(-scrollStep, scrollStep)
        dragOffset += scrollState.scrollBy(step)
        swapPassedItems()
    }

    private fun swapPassedItems() {
        val held = heldId ?: return
        while (dragOffset != 0f) {
            val later = dragOffset > 0f
            val before = preview ?: return
            val after = before.movedOneStep(id = held, later = later)
            if (after == null) {
                // Nothing is left to pass: the item stays at the end, whatever the finger does.
                travelled -= dragOffset
                dragOffset = 0f
                return
            }
            val passedId = after[before.indexOf(held)]
            val passed = places[passedId]?.let(::sizeOf) ?: return
            val step = passed + spacing
            // Half of the whole step, gap included: any less and the two would swap back at once.
            if (abs(dragOffset) <= step / 2f) return
            preview = after
            dragOffset += if (later) -step else step
            val heldStep = (places[held]?.let(::sizeOf) ?: 0f) + spacing
            slide(id = passedId, from = if (later) heldStep else -heldStep)
        }
    }

    /** From where it was to where it is now, in place of a jump. */
    private fun slide(id: String, from: Float) {
        sliding[id]?.cancel()
        slides[id] = from + slideOf(id)
        sliding[id] = scope.launch {
            animate(initialValue = slideOf(id), targetValue = 0f) { value, _ -> slides[id] = value }
            slides.remove(id)
        }
    }

    private fun settle() {
        settling = scope.launch {
            animate(initialValue = dragOffset, targetValue = 0f) { value, _ -> dragOffset = value }
            reset()
        }
    }

    private fun reset() {
        dragging = false
        preview = null
        heldId = null
        dragOffset = 0f
    }

    private fun startOf(id: String): Float {
        val bounds = viewport ?: return 0f
        val item = places[id] ?: return 0f
        if (!bounds.isAttached || !item.isAttached) return 0f
        return bounds.localPositionOf(item, Offset.Zero).along()
    }

    private fun Offset.along(): Float = if (orientation == Orientation.Horizontal) x else y

    private fun sizeOf(coordinates: LayoutCoordinates): Float =
        if (orientation == Orientation.Horizontal) coordinates.size.width.toFloat()
        else coordinates.size.height.toFloat()
}

/** @param ids What can be moved, in the order it is shown. [spacing] is the gap between two. */
@Composable
fun rememberReorderState(
    ids: List<String>,
    orientation: Orientation,
    onReorder: (ids: List<String>) -> Unit,
    spacing: Dp = 0.dp,
): ReorderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val reordered by rememberUpdatedState(onReorder)
    val state = remember(orientation, scrollState, scope, density, spacing) {
        with(density) {
            ReorderState(
                orientation = orientation,
                scrollState = scrollState,
                scope = scope,
                spacing = spacing.toPx(),
                scrollEdge = ScrollEdge.toPx(),
                scrollStep = ScrollStep.toPx(),
                onReorder = { changed -> reordered(changed) },
            )
        }
    }
    LaunchedEffect(state, ids) { state.onIdsChanged(ids = ids) }
    LaunchedEffect(state, state.heldId) {
        if (state.heldId == null) return@LaunchedEffect
        // Each move of the finger may reach an edge; what is there scrolls until it has been seen.
        snapshotFlow { state.travelled }.collect { state.scrollWhileAtEdge() }
    }
    return state
}
