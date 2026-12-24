package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.shedwar.domain.battle.Fighter
import kotlin.math.PI
import kotlin.math.sin

private const val TUMBLE = 0.75f
private const val BEAM = 1.1f

/**
 * Somebody who is no longer in the war: knocked over, or taken up into the sky.
 *
 * @param from where they were last seen.
 * @param waits how long until the shot that knocks them over is there.
 */
internal class Leaver(
    val fighter: Fighter,
    val from: Float,
    val depth: Float,
    val taken: Boolean,
    private var waits: Float = 0f,
) {
    private var part = 0f

    val waiting: Boolean get() = part == 0f
    val done: Boolean get() = part >= 1
    val lift: Float get() = if (taken) part * part * 330 else sin(part * PI.toFloat()) * 58
    val back: Float get() = if (taken) 0f else part * 86
    val turn: Float get() = part * if (taken) 60f else 420f
    val fade: Float get() = (2 - part * 2).coerceAtMost(1f)

    fun onFrame(seconds: Float) {
        waits -= seconds
        if (waits <= 0) part += seconds / if (taken) BEAM else TUMBLE
    }
}
