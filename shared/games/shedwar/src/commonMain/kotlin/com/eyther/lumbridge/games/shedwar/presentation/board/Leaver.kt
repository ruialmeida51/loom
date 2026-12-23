package com.eyther.lumbridge.games.shedwar.presentation.board

import com.eyther.lumbridge.games.shedwar.domain.battle.Fighter
import kotlin.math.PI
import kotlin.math.sin

private const val TUMBLE = 0.6f
private const val BEAM = 1.1f

/** Somebody who is no longer in the war: knocked over, or taken up into the sky. */
internal class Leaver(val fighter: Fighter, val depth: Float, val taken: Boolean) {
    private var part = 0f

    val done: Boolean get() = part >= 1
    val lift: Float get() = if (taken) part * part * 330 else sin(part * PI.toFloat()) * 26
    val back: Float get() = if (taken) 0f else part * 34
    val turn: Float get() = part * if (taken) 60f else 150f
    val fade: Float get() = (2 - part * 2).coerceAtMost(1f)

    fun onFrame(seconds: Float) {
        part += seconds / if (taken) BEAM else TUMBLE
    }
}
