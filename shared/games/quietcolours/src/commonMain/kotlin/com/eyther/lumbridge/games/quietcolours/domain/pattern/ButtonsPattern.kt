package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain
import kotlin.math.hypot

private const val GAP = 3.0
private const val SMALLEST_BUTTON = 9.0

// A tin of buttons tipped out: each one grows until it nearly touches its neighbours.
internal val ButtonsPattern = PatternMaker { dice ->
    buildList {
        add(groundPiece())
        scatter(dice).forEach { spot -> addAll(button(dice = dice, spot = spot)) }
    }
}

private class Spot(val x: Double, val y: Double, val radius: Double)

private fun scatter(dice: Dice): List<Spot> = buildList {
    repeat(900) { attempt ->
        val x = dice.between(0.0, 360.0)
        val y = dice.between(0.0, 640.0)
        // The first few may grow large, the next ones medium, and the rest fill what is left.
        val largest = when {
            attempt < 6 -> 88.0
            attempt < 80 -> 52.0
            else -> 30.0
        }
        val room = minOfOrNull { spot -> hypot(spot.x - x, spot.y - y) - spot.radius - GAP }
        val radius = (room ?: largest).coerceAtMost(largest)

        if (radius > SMALLEST_BUTTON) add(Spot(x = x, y = y, radius = radius))
    }
}

private fun button(dice: Dice, spot: Spot): List<PieceDomain> {
    fun circle(colour: Int, share: Double): PieceDomain =
        PieceDomain(
            colour = colour,
            outline = Outlines.circle(x = spot.x, y = spot.y, radius = spot.radius * share),
        )

    val colour = dice.whole(FIRST_BRIGHT, LAST_COLOUR)
    return when {
        spot.radius > 24 -> PatternWheel(
            dice = dice,
            x = spot.x,
            y = spot.y,
            radius = spot.radius,
            petals = dice.pick(listOf(6, 8, 10)),
        )
            .make()
        spot.radius > 14 -> listOf(
            circle(colour = colour, share = 1.0),
            circle(colour = LIGHT, share = 0.66),
            circle(colour = if (colour == LAST_COLOUR) FIRST_BRIGHT else colour + 1, share = 0.36),
        )
        else -> listOf(circle(colour = colour, share = 1.0))
    }
}
