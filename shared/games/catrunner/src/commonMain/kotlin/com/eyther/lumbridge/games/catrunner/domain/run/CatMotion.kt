package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import kotlinx.coroutines.flow.firstOrNull

private const val HALF_WIDTH = 12f
private const val STEP_UP = 2f
private const val LONG_AGO = 1f
private const val LONGEST_JUMP = 3f

/** The cat one step later. A tenth of a second of this is six of them. */
internal fun CatDomain.stepped(speed: Float, roofs: List<RoofDomain>): CatDomain {
    val moved = copy(
        x = x + speed * RunTuning.STEP,
        wants = wants - RunTuning.STEP,
    ).jumpedIfWanted()
    val roof = roofs.under(moved.x)
    val stays = moved.onRoof && roof != null && roof.y <= moved.y + STEP_UP
    return if (stays) moved else moved.fallen(roof)
}

internal fun List<RoofDomain>.under(x: Float): RoofDomain? =
    firstOrNull { roof -> x + HALF_WIDTH > roof.x && x - HALF_WIDTH < roof.end }

/** How far a full jump carries when it lands [rise] higher. Every gap is made from this. */
internal fun fullJump(speed: Float, rise: Float): Float {
    var jump = CatDomain(onRoof = false, held = true, holdLeft = RunTuning.HOLD)
        .copy(fall = -RunTuning.JUMP)
    var seconds = 0f
    while (seconds < LONGEST_JUMP && (jump.fall <= 0 || jump.y < -rise)) {
        jump = jump.fallen(roof = null)
        seconds += RunTuning.STEP
    }
    return speed * seconds
}

private fun CatDomain.jumpedIfWanted(): CatDomain = when {
    wants <= 0 -> this
    onRoof || airFor < RunTuning.LATE_JUMP -> copy(
        fall = -RunTuning.JUMP,
        holdLeft = RunTuning.HOLD,
        onRoof = false,
        airFor = LONG_AGO,
        wants = 0f,
    )
    secondJump -> copy(
        fall = -RunTuning.SECOND_JUMP,
        holdLeft = RunTuning.SECOND_HOLD,
        secondJump = false,
        wants = 0f,
    )
    else -> this
}

private fun CatDomain.fallen(roof: RoofDomain?): CatDomain {
    val lighter = held && holdLeft > 0
    val pull = RunTuning.GRAVITY * if (lighter) RunTuning.HELD_GRAVITY else 1f
    val before = if (onRoof) 0f else fall
    val after = (before + pull * RunTuning.STEP).coerceAtMost(RunTuning.MOST_FALL)
    val down = y + after * RunTuning.STEP
    val lands = roof != null && after >= 0 && down >= roof.y &&
        y <= roof.y + RunTuning.EDGE_CATCH
    if (roof != null && lands) return landedOn(roof)
    return copy(
        y = down,
        fall = after,
        onRoof = false,
        airFor = (if (onRoof) 0f else airFor) + RunTuning.STEP,
        holdLeft = holdLeft - RunTuning.STEP,
    )
}

private fun CatDomain.landedOn(roof: RoofDomain) = copy(
    y = roof.y,
    fall = 0f,
    onRoof = true,
    airFor = 0f,
    secondJump = true,
)
