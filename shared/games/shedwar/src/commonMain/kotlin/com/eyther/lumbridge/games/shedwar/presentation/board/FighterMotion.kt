package com.eyther.lumbridge.games.shedwar.presentation.board

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private const val SWING = 0.28f
private const val FLASH = 0.1f
private const val REELING = 0.22f

// How quickly somebody is drawn where they are. The war moves in steps that an eye can see.
private const val CATCHES_UP = 16f

/** How one fighter moves on the board. It means nothing to the war. */
internal class FighterMotion(number: Int) {
    private var swinging = 0f
    private var flashing = 0f
    private var reeling = 0f
    private var walked = number * 1.7f
    private var before = Float.NaN

    // Where on the garden they are drawn.
    var at = Float.NaN
        private set

    // How long until the shot that hits them is there.
    var untilHit = 0f
        private set

    // Not everybody walks on the same line.
    val depth: Float = (number * 5 % 13) - 4f
    val struck: Boolean get() = untilHit <= 0 && flashing > 0

    // From 1 just after a hit down to 0.
    val knocked: Float
        get() = if (untilHit > 0) 0f else (reeling / REELING).coerceIn(0f, 1f)
    val reach: Float get() = if (swinging > 0) sin(swinging / SWING * PI.toFloat()) else 0f
    val hop: Float get() = abs(sin(walked)) * 3
    val lean: Float get() = sin(walked) * 4

    fun onFrame(seconds: Float, at: Float) {
        swinging -= seconds
        if (untilHit > 0) {
            untilHit -= seconds
        } else {
            flashing -= seconds
            reeling -= seconds
        }
        this.at = when {
            this.at.isNaN() -> at
            else -> this.at + (at - this.at) * (seconds * CATCHES_UP).coerceAtMost(1f)
        }
        if (!before.isNaN() && before != at) walked += seconds * 9
        before = at
    }

    fun onSwing() {
        swinging = SWING
    }

    fun onStruck() {
        flashing = FLASH
        reeling = REELING
    }

    fun onShotAt() {
        untilHit = Shot.FLIGHT
    }
}
