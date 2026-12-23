package com.eyther.lumbridge.games.quietcolours.domain.pattern

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * A round flower of rings, each made of petals, beads, points or a plain band.
 *
 * @param petals How many petals a ring has. A big wheel doubles it in its outer rings.
 */
internal class PatternWheel(
    private val dice: Dice,
    private val x: Double,
    private val y: Double,
    private val radius: Double,
    private val petals: Int,
) {
    private enum class Ring { PETALS, DOUBLE_PETALS, BEADS, POINTS, BAND }

    private val pieces = mutableListOf<PieceDomain>()
    private var lastColour = GROUND

    fun make(): List<PieceDomain> {
        var edge = radius
        addCircle(edge)
        while (edge > radius * 0.16 && edge > SMALLEST_RING) {
            val width = max(edge * dice.between(0.2, 0.34), SMALLEST_RING)
            addRing(edge = edge, width = width)
            edge -= width
            addCircle(edge)
        }
        addCircle(max(edge * 0.55, SMALLEST_CENTRE))

        return pieces
    }

    private fun addRing(edge: Double, width: Double) {
        val count = if (edge > 60 && radius > 120) petals * 2 else petals
        val half = PI / count
        val shift = dice.pick(listOf(0.0, 0.5))
        val first = nextColour()
        val second = if (dice.chance(0.4)) nextColour() else first
        // A bead any smaller could not be tapped, so a thin ring stays a plain band.
        val roomForBeads = min(width * 0.42, (edge - width / 2) * half * 0.6)
        val ring = if (roomForBeads < SMALLEST_BEAD) Ring.BAND else dice.pick(RING_CHOICES)

        fun around(place: (angle: Double, colour: Int) -> Unit) = repeat(count) { index ->
            val angle = (index + shift) / count * Outlines.FULL_TURN
            place(angle, if (index % 2 == 0) first else second)
        }

        when (ring) {
            Ring.PETALS -> around { angle, colour ->
                addPetal(colour, edge - width * 1.25, edge - 2, angle, half * 0.8)
            }
            Ring.DOUBLE_PETALS -> {
                around { angle, colour ->
                    addPetal(colour, edge - width * 1.25, edge - 2, angle, half * 0.8)
                }
                val inner = nextColour()
                around { angle, _ ->
                    addPetal(inner, edge - width * 1.1, edge - width * 0.35, angle, half * 0.4)
                }
            }
            Ring.BEADS -> {
                val middle = edge - width / 2
                val size = min(width * 0.42, middle * half * 0.82)
                val inner = nextColour()
                around { angle, colour ->
                    addBead(colour, middle, angle, size)
                    if (size > 8) addBead(inner, middle, angle, size * 0.48)
                }
            }
            Ring.POINTS -> around { angle, colour ->
                addPiece(
                    colour,
                    Outlines.polygon(
                        at(edge - width, angle - half * 0.95),
                        at(edge - 2, angle),
                        at(edge - width, angle + half * 0.95),
                    ),
                )
            }
            Ring.BAND -> Unit
        }
    }

    private fun addPetal(
        colour: Int,
        inner: Double,
        outer: Double,
        angle: Double,
        spread: Double,
    ) = addPiece(
        colour,
        Outlines.petal(
            x = x,
            y = y,
            inner = inner,
            outer = outer,
            angle = angle,
            spread = spread,
        ),
    )

    private fun addBead(colour: Int, distance: Double, angle: Double, size: Double) {
        val (beadX, beadY) = at(distance, angle)
        addPiece(colour, Outlines.circle(x = beadX, y = beadY, radius = size))
    }

    private fun addCircle(size: Double) =
        addPiece(nextColour(), Outlines.circle(x = x, y = y, radius = size))

    private fun addPiece(colour: Int, outline: String) {
        pieces += PieceDomain(colour = colour, outline = outline)
    }

    private fun at(distance: Double, angle: Double): Pair<Double, Double> =
        x + distance * cos(angle) to y + distance * sin(angle)

    /** Never the colour used just before, so neighbouring rings stay apart. */
    private fun nextColour(): Int {
        val colour = dice.pick((DARK..LAST_COLOUR).filter { it != lastColour })
        lastColour = colour

        return colour
    }

    private companion object {
        const val SMALLEST_RING = 5.0
        const val SMALLEST_BEAD = 2.6
        const val SMALLEST_CENTRE = 3.4
        val RING_CHOICES = listOf(
            Ring.PETALS,
            Ring.PETALS,
            Ring.BEADS,
            Ring.POINTS,
            Ring.BAND,
            Ring.DOUBLE_PETALS,
        )
    }
}
