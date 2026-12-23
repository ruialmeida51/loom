package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain
import kotlin.math.max
import kotlin.math.min

/**
 * The room the picture has, in pixels, and where it may go in it.
 *
 * @param top How much controls cover at the top.
 * @param bottom How much controls cover at the bottom.
 */
internal data class BoardFrame(
    val width: Float,
    val height: Float,
    val top: Float,
    val bottom: Float,
    val density: Float,
) {
    // A tiny window may have less than nothing left between the controls.
    private val room = max(SMALLEST_ROOM * density, height - top - bottom)
    private val fit = min(width / PictureDomain.WIDTH, room / PictureDomain.HEIGHT)

    // All of the picture, in the middle of the room.
    val whole: Viewport = settled(Viewport(zoom = 1f, x = 0f, y = 0f))

    /** Pixels for each picture unit. */
    fun scale(zoom: Float): Float = fit * zoom

    /** Where a finger's [wanted] view ends up: it gives, less and less, past the edges. */
    fun stretched(wanted: Viewport, pivot: Offset): Viewport {
        val zoom = when {
            wanted.zoom < 1f -> 1f - give((1f - wanted.zoom) * OUT_FEEL) / OUT_FEEL
            wanted.zoom > MAX_ZOOM -> MAX_ZOOM + give((wanted.zoom - MAX_ZOOM) * IN_FEEL) / IN_FEEL
            else -> wanted.zoom
        }
        val held = wanted.zoomedTo(zoom = zoom, pivot = pivot)

        return held.copy(
            x = stretched(held.x, horizontal(zoom)),
            y = stretched(held.y, vertical(zoom)),
        )
    }

    /** The nearest view with no gap at an edge, for when the fingers let go. */
    fun settled(view: Viewport): Viewport {
        val zoom = view.zoom.coerceIn(1f, MAX_ZOOM)

        return Viewport(
            zoom = zoom,
            x = view.x.coerceIn(horizontal(zoom)),
            y = view.y.coerceIn(vertical(zoom)),
        )
    }

    /** The view at [zoom] that brings [spot] to [at], or as near as the edges allow. */
    fun showing(spot: PieceSpotDomain, zoom: Float, at: Offset = middle()): Viewport =
        settled(
            Viewport(
                zoom = zoom,
                x = at.x - spot.x * scale(zoom),
                y = at.y - spot.y * scale(zoom),
            ),
        )

    private fun middle(): Offset = Offset(x = width / 2, y = top + room / 2)

    private fun horizontal(zoom: Float): ClosedFloatingPointRange<Float> {
        val size = PictureDomain.WIDTH * scale(zoom)
        val centred = (width - size) / 2

        return min(centred, width - size)..max(0f, centred)
    }

    private fun vertical(zoom: Float): ClosedFloatingPointRange<Float> {
        val size = PictureDomain.HEIGHT * scale(zoom)
        val centred = top + (room - size) / 2

        return if (size <= room) centred..centred else (top + room - size)..top
    }

    private fun stretched(value: Float, range: ClosedFloatingPointRange<Float>): Float =
        when {
            value < range.start -> range.start - give((range.start - value) / density) * density
            value > range.endInclusive ->
                range.endInclusive + give((value - range.endInclusive) / density) * density
            else -> value
        }

    // Half as far as the finger to begin with, and never more than the limit.
    private fun give(distance: Float): Float = distance / 2 * GIVE / (GIVE + distance / 2)

    companion object {
        const val MAX_ZOOM = 9f
        private const val SMALLEST_ROOM = 120f
        private const val GIVE = 220f
        private const val OUT_FEEL = 400f
        private const val IN_FEEL = 40f
    }
}

/** The same view at another zoom, with the point under [pivot] staying where it is. */
internal fun Viewport.zoomedTo(zoom: Float, pivot: Offset): Viewport {
    val change = zoom / this.zoom

    return Viewport(
        zoom = zoom,
        x = pivot.x - (pivot.x - x) * change,
        y = pivot.y - (pivot.y - y) * change,
    )
}
