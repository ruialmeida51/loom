package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import kotlin.math.exp
import kotlin.math.sin

private const val SHAKES_FOR = 0.2f
private const val SHAKES = 95f
private const val CAT_AT = 118f

// On a wide board the cat runs a little further in.
private const val WIDE_FROM = 420f
private const val WIDE_SHARE = 0.2f
private const val WIDE_MOST = 127f
private const val HOME_SHARE = 0.6f
private const val SLIDES_OVER = 3f

// How high above the ground the board lets the cat get before it goes up with it.
private const val ROOM = 230f
private const val STANDS_SHARE = 0.45f
private const val JUMPS_SHARE = 0.8f
private const val DEEP = 40f
private const val LOOKS_AHEAD = 30f
private const val GOES_UP = 4.5f
private const val GOES_DOWN = 7f
private const val STREET_FOLLOWS = 5f

private const val DASH_LEAVES = 0.5f
private const val CATCHES_UP = 3.6f

/**
 * Where the board looks. Along the way it stays with the cat, and only a dash gets a little ahead.
 * It goes up when the cat does, and never for a jump on the spot.
 */
internal class RunCamera {
    // How far along the cat is, in pixels of the drawings, and how far up the board looks.
    var x = 0f
        private set
    var up = 0f
        private set

    // The roofs around the cat, below which it gets dark.
    var ground = 0f
        private set
    private var stood = 0f
    private var behind = 0f
    private var left = 0f
    private var catAt = 0f
    private var catGoesTo = CAT_AT
    private var joltLeft = 0f
    private var jolt = 0f

    fun lookAt(area: Rect, isHome: Boolean) {
        left = area.left
        catGoesTo = if (isHome) {
            area.width * HOME_SHARE
        } else {
            CAT_AT + ((area.width - WIDE_FROM) * WIDE_SHARE).coerceIn(0f, WIDE_MOST)
        }
        if (catAt == 0f) catAt = catGoesTo
    }

    fun follow(run: EscapeRun, seconds: Float) {
        val cat = run.cat
        val seen = run.seen
        if (cat.dashing > 0) behind += run.level.speed * DASH_LEAVES * seconds
        behind -= behind * part(pace = CATCHES_UP, seconds = seconds)
        x = seen.x - behind
        catAt += (catGoesTo - catAt) * part(pace = SLIDES_OVER, seconds = seconds)
        joltLeft = (joltLeft - seconds).coerceAtLeast(0f)
        if (run.phase == RunPhaseDomain.LOST) return
        val next = run.level.houses.firstOrNull { it.end > seen.x + LOOKS_AHEAD }?.height ?: stood
        ground += (next - ground) * part(pace = STREET_FOLLOWS, seconds = seconds)
        if (cat.onFeet || cat.climbs != null) stood = seen.height
        val wanted = if (seen.height < next - DEEP) {
            minOf(next, seen.height + DEEP)
        } else {
            maxOf(next, stood - ROOM * STANDS_SHARE, seen.height - ROOM * JUMPS_SHARE)
        }
        val pace = if (wanted < up) GOES_DOWN else GOES_UP
        up += (wanted - up) * part(pace = pace, seconds = seconds)
    }

    /** The cat goes on somewhere else. */
    fun jumpTo(run: EscapeRun) {
        stood = run.cat.height
        up = stood
        ground = stood
        behind = 0f
        x = run.cat.x
    }

    /** Shakes it a little, for what hurts. */
    fun jolt(points: Float) {
        jolt = points
        joltLeft = SHAKES_FOR
    }

    fun across(x: Float): Float = left + catAt + (x - this.x) * PIXEL

    fun down(height: Float): Float =
        STREET - (height - up) * PIXEL + sin(joltLeft * SHAKES) * jolt * joltLeft / SHAKES_FOR

    fun spot(x: Float, height: Float): Offset = Offset(x = across(x), y = down(height))

    private fun part(pace: Float, seconds: Float): Float = 1 - exp(-pace * seconds)

    companion object {
        // Where the cat's feet are on the board when it just runs.
        const val STREET = 590f
    }
}
