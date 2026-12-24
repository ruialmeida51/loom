package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.run.speedAt
import kotlin.math.sin

private const val CLOSEST = 1.3f
private const val FURTHEST = 0.8f
private const val FULL_CIRCLE_SPEED = 205f
private const val SLOWEST = 230f
private const val CAT_AT = 76f
private const val CHASED_AT = 146f
private const val CHASED_ZOOM = 0.78f
private const val ROOF_AT = 625f
private const val JOLT_WEARS_OFF = 5f
private const val JOLT_PACE = 70f

/** Follows the cat, and steps back as it gets faster so there is time to see what is coming. */
internal class Camera {
    private var x = 0f
    private var height = 0f
    private var jolt = 0f
    private var time = 0f

    var zoom = CLOSEST
        private set

    // Where the cat is on the board. Further in when there is somebody behind it to see.
    var catAt = CAT_AT
        private set

    // For what is far away and moves less.
    val across: Float get() = x
    val down: Float get() = height

    /** @param chased leaves room for who is behind the cat. */
    fun follow(cat: CatDomain, seconds: Float, chased: Boolean) {
        x = cat.x
        time += seconds
        jolt -= jolt * (seconds * JOLT_WEARS_OFF).coerceAtMost(1f)
        val fast = ((speedAt(cat.x) - SLOWEST) / FULL_CIRCLE_SPEED).coerceIn(0f, 1f)
        val near = CLOSEST - fast * (CLOSEST - FURTHEST)
        val wanted = if (chased) near * CHASED_ZOOM else near
        zoom += (wanted - zoom) * (seconds * 2).coerceAtMost(1f)
        catAt += ((if (chased) CHASED_AT else CAT_AT) - catAt) * (seconds * 2).coerceAtMost(1f)
        height += (cat.y * 0.55f + 10 - height) * (seconds * 4).coerceAtMost(1f)
    }

    /** Shakes for a moment, as many points as [strength]. */
    fun jolt(strength: Float) {
        jolt = maxOf(jolt, strength)
    }

    fun across(x: Float): Float = catAt + (x - this.x) * zoom

    fun down(y: Float): Float =
        ROOF_AT + (y - height) * zoom + sin(time * JOLT_PACE) * jolt

    fun spot(x: Float, y: Float) = Offset(x = across(x), y = down(y))
}
