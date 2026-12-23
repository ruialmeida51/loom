package com.eyther.lumbridge.games.upstairs.presentation.board

import kotlin.math.PI
import kotlin.math.sin

private const val ARRIVING = 3f
private const val SLIDING = 10f
private const val FLASH = 0.16f
private const val LUNGE = 0.35f
private const val FALLING = 0.5f

/** How one foe moves on the board. It means nothing to the fight. */
internal class FoeMotion(var x: Float) {
    private var placed = false
    private var flash = 0f
    private var lunging = 0f
    private var falling = 0f
    private var arrived = 0f

    val struck: Boolean get() = flash > 0
    val leaving: Boolean get() = falling > 0
    val size: Float get() = 0.6f + 0.4f * arrived
    val reach: Float get() = if (lunging > 0) sin(lunging / LUNGE * PI.toFloat()) else 0f
    val fade: Float get() = (falling * 2).coerceAtMost(1f)

    fun onFrame(seconds: Float, place: Float) {
        flash -= seconds
        lunging -= seconds
        falling -= seconds
        arrived = (arrived + seconds * ARRIVING).coerceAtMost(1f)
        x = if (placed) x + (place - x) * (seconds * SLIDING).coerceAtMost(1f) else place
        placed = true
    }

    fun onStruck() {
        flash = FLASH
    }

    fun onLunge() {
        lunging = LUNGE
    }

    fun onFell() {
        falling = FALLING
    }
}
