package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.PlaceTuning
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain

private const val HALF_WIDTH = 12f
private const val STEP_UP = 2f
private const val LONG_AGO = 1f
private const val LONGEST_JUMP = 3f

/**
 * The cat one step later. A tenth of a second of this is six of them.
 *
 * @param seconds how long the run has lasted, for the roofs that move.
 */
internal fun CatDomain.stepped(
    speed: Float,
    roofs: List<RoofDomain>,
    seconds: Float,
): CatDomain {
    val moved = copy(
        x = x + speed * (1 + slide * PlaceTuning.ICE_FASTER) * RunTuning.STEP,
        wants = wants - RunTuning.STEP,
    ).jumpedIfWanted()
    val roof = roofs.under(moved.x)
    val floor = when {
        roof != null -> roof.heightAt(seconds)
        dashes -> roofs.bridgeAt(x = moved.x, seconds = seconds)
        else -> null
    }
    val stays = moved.onRoof && floor != null && (dashes || floor <= moved.y + STEP_UP)
    val next = if (floor != null && stays) moved.copy(y = floor) else moved.fallen(floor)
    val thrown = next.onRoof && roof?.kind == RoofKindDomain.AWNING && !dashes
    if (roof == null || !thrown) return next.slid(roof)
    return next.thrownTo(target = roofs[roofs.indexOf(roof) + 1], speed = speed)
}

internal fun List<RoofDomain>.under(x: Float): RoofDomain? =
    firstOrNull { roof -> x + HALF_WIDTH > roof.x && x - HALF_WIDTH < roof.end }

/** How far a full jump carries when it lands [rise] higher. Every gap is made from this. */
internal fun fullJump(speed: Float, rise: Float): Float {
    var jump = CatDomain(onRoof = false, held = true, holdLeft = RunTuning.HOLD)
        .copy(fall = -RunTuning.JUMP)
    var seconds = 0f
    while (seconds < LONGEST_JUMP && (jump.fall <= 0 || jump.y < -rise)) {
        jump = jump.fallen(floor = null)
        seconds += RunTuning.STEP
    }
    return speed * seconds
}

/** Between two roofs: a straight line from the end of one to the start of the next. */
internal fun List<RoofDomain>.bridgeAt(x: Float, seconds: Float): Float? {
    val to = firstOrNull { it.x > x } ?: return null
    val from = lastOrNull { it.end < x } ?: return to.heightAt(seconds)
    val part = (x - from.end) / (to.x - from.end)
    val start = from.heightAt(seconds)
    return start + (to.heightAt(seconds) - start) * part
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
    airJumps > 0 -> copy(
        fall = -RunTuning.SECOND_JUMP,
        holdLeft = RunTuning.SECOND_HOLD,
        airJumps = airJumps - 1,
        wants = 0f,
    )
    else -> this
}

private fun CatDomain.fallen(floor: Float?): CatDomain {
    val lighter = held && holdLeft > 0
    val pull = RunTuning.GRAVITY * if (lighter) RunTuning.HELD_GRAVITY else 1f
    val before = if (onRoof) 0f else fall
    val after = (before + pull * RunTuning.STEP).coerceAtMost(RunTuning.MOST_FALL)
    val down = y + after * RunTuning.STEP
    val lands = floor != null && after >= 0 && down >= floor &&
        (dashes || y <= floor + RunTuning.EDGE_CATCH)
    if (floor != null && lands) return landedAt(floor)
    return copy(
        y = down,
        fall = after,
        onRoof = false,
        airFor = (if (onRoof) 0f else airFor) + RunTuning.STEP,
        holdLeft = holdLeft - RunTuning.STEP,
    )
}

private fun CatDomain.landedAt(floor: Float) = copy(
    y = floor,
    fall = 0f,
    onRoof = true,
    airFor = 0f,
    airJumps = mostAirJumps,
)

// Exactly as hard as it takes to come down in the right place, wherever it was stepped on.
private fun CatDomain.thrownTo(target: RoofDomain, speed: Float): CatDomain {
    val to = if (target.kind == RoofKindDomain.AWNING) {
        target.middle
    } else {
        target.x + speed * PlaceTuning.THROWN_ON_TO_ROOF
    }
    val time = ((to - x) / speed)
        .coerceIn(PlaceTuning.SHORTEST_THROW, PlaceTuning.LONGEST_THROW)
    return copy(
        fall = (target.y - y) / time - RunTuning.GRAVITY * time / 2,
        holdLeft = 0f,
        onRoof = false,
        airFor = LONG_AGO,
        wants = 0f,
        bounces = bounces + 1,
    )
}

// Whatever it has under its feet when it jumps, it keeps in the air.
private fun CatDomain.slid(roof: RoofDomain?): CatDomain {
    if (!onRoof) return this
    val change = if (roof?.kind == RoofKindDomain.ICE) {
        PlaceTuning.ICE_STARTS
    } else {
        -PlaceTuning.ICE_WEARS_OFF
    }
    val slid = (slide + change * RunTuning.STEP).coerceIn(0f, 1f)
    return if (slid == slide) this else copy(slide = slid)
}
