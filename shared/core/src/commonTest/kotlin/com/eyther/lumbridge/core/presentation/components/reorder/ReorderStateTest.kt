package com.eyther.lumbridge.core.presentation.components.reorder

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest

private const val VIEWPORT = 300
private const val PILL = 80
private const val GAP = 10
private const val EDGE = 30
private const val MAX_FRAMES = 2_000
private const val FRAME_NANOS = 16_000_000L

class ReorderStateTest {
    private val pills = List(8) { index -> "pill$index" }
    private val lastScroll = pills.size * (PILL + GAP) - VIEWPORT

    @Test
    fun aPillHeldStillAtTheEndTravelsPastEveryOther() = runTest {
        val scroll = ScrollState(initial = 0)
        val state = stateOf(scroll = scroll)

        state.onStart(id = "pill0")
        state.onDrag(amount = 220f)
        state.scrollUntilStill()

        assertEquals(pills.drop(1) + "pill0", state.arrange(items = pills) { it })
        assertTrue(scroll.value > lastScroll - EDGE)
    }

    @Test
    fun aPillHeldStillAtTheStartTravelsPastEveryOther() = runTest {
        val scroll = ScrollState(initial = lastScroll)
        val state = stateOf(scroll = scroll)

        state.onStart(id = "pill7")
        state.onDrag(amount = -220f)
        state.scrollUntilStill()

        assertEquals(listOf("pill7") + pills.dropLast(1), state.arrange(items = pills) { it })
        assertEquals(0, scroll.value)
    }

    @Test
    fun pickingAPillUpNearAnEdgeScrollsNothing() = runTest {
        val scroll = ScrollState(initial = 100)
        val state = stateOf(scroll = scroll)

        // One sticks out at the start and the other at the end; a resting finger trembles.
        listOf("pill1" to -2f, "pill4" to 2f).forEach { (id, tremble) ->
            state.onStart(id = id)
            state.onDrag(amount = tremble)
            state.scrollUntilStill()
            state.onCancel()
        }

        assertEquals(100, scroll.value)
    }

    @Test
    fun aPillTakenAwayFromTheEdgeStopsScrolling() = runTest {
        val scroll = ScrollState(initial = 0)
        val state = stateOf(scroll = scroll)
        state.onStart(id = "pill0")
        state.onDrag(amount = 220f)
        repeat(times = 20) { state.scrollTowardsEdge() }
        val scrolled = scroll.value
        assertTrue(scrolled > 0)

        state.onDrag(amount = -120f)
        state.scrollUntilStill()

        assertEquals(scrolled, scroll.value)
    }

    private suspend fun ReorderState.scrollUntilStill() {
        repeat(times = MAX_FRAMES) {
            if (overshoot() == 0f) return
            scrollTowardsEdge()
        }
        error("Still scrolling after $MAX_FRAMES frames")
    }

    /** Eight pills of one size in a row, as wide as the state's own preview arranges them. */
    private fun TestScope.stateOf(scroll: ScrollState): ReorderState {
        val state = ReorderState(
            orientation = Orientation.Horizontal,
            scrollState = scroll,
            scope = CoroutineScope(backgroundScope.coroutineContext + InstantFrames()),
            spacing = GAP.toFloat(),
            scrollEdge = EDGE.toFloat(),
            scrollStep = 12f,
            onReorder = {},
        )
        state.viewport = Placed(size = IntSize(width = VIEWPORT, height = PILL), left = { 0f })
        state.onIdsChanged(ids = pills)
        pills.forEach { id ->
            state.onPlaced(
                id = id,
                coordinates = Placed(
                    size = IntSize(width = PILL, height = PILL),
                    left = {
                        val index = state.arrange(items = pills) { it }.indexOf(id)
                        (index * (PILL + GAP) - scroll.value).toFloat()
                    },
                ),
            )
        }
        return state
    }

    private class InstantFrames : MonotonicFrameClock {
        private var time = 0L

        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
            time += FRAME_NANOS
            return onFrame(time)
        }
    }

    /** A place in the viewport, [left] pixels from its start. */
    private class Placed(override val size: IntSize, val left: () -> Float) : LayoutCoordinates {
        override val providedAlignmentLines: Set<AlignmentLine> = emptySet()
        override val parentLayoutCoordinates: LayoutCoordinates? = null
        override val parentCoordinates: LayoutCoordinates? = null
        override val isAttached: Boolean = true

        override fun windowToLocal(relativeToWindow: Offset): Offset =
            relativeToWindow - Offset(x = left(), y = 0f)

        override fun localToWindow(relativeToLocal: Offset): Offset =
            relativeToLocal + Offset(x = left(), y = 0f)

        override fun localToRoot(relativeToLocal: Offset): Offset = localToWindow(relativeToLocal)

        override fun localPositionOf(
            sourceCoordinates: LayoutCoordinates,
            relativeToSource: Offset,
        ): Offset = windowToLocal(sourceCoordinates.localToWindow(relativeToSource))

        override fun localBoundingBoxOf(
            sourceCoordinates: LayoutCoordinates,
            clipBounds: Boolean,
        ): Rect = Rect(
            offset = localPositionOf(sourceCoordinates, Offset.Zero),
            size = Size(
                width = sourceCoordinates.size.width.toFloat(),
                height = sourceCoordinates.size.height.toFloat(),
            ),
        )

        override fun get(alignmentLine: AlignmentLine): Int = AlignmentLine.Unspecified
    }
}
