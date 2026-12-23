package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.run.speedAt

private const val CLOSEST = 1.3f
private const val FURTHEST = 0.8f
private const val FULL_CIRCLE_SPEED = 205f
private const val SLOWEST = 225f
internal const val CAT_AT = 76f
private const val ROOF_AT = 625f

/** Follows the cat, and steps back as it gets faster so there is time to see what is coming. */
internal class Camera {
    private var x = 0f
    private var height = 0f

    var zoom = CLOSEST
        private set

    // For what is far away and moves less.
    val across: Float get() = x
    val down: Float get() = height

    fun follow(cat: CatDomain, seconds: Float) {
        x = cat.x
        val fast = ((speedAt(cat.x) - SLOWEST) / FULL_CIRCLE_SPEED).coerceIn(0f, 1f)
        val wanted = CLOSEST - fast * (CLOSEST - FURTHEST)
        zoom += (wanted - zoom) * (seconds * 2).coerceAtMost(1f)
        height += (cat.y * 0.55f + 10 - height) * (seconds * 4).coerceAtMost(1f)
    }

    fun across(x: Float): Float = CAT_AT + (x - this.x) * zoom

    fun down(y: Float): Float = ROOF_AT + (y - height) * zoom

    fun spot(x: Float, y: Float) = Offset(x = across(x), y = down(y))
}
