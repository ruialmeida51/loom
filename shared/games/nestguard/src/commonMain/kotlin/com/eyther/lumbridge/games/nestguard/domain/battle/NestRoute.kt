package com.eyther.lumbridge.games.nestguard.domain.battle

import kotlin.math.hypot

/**
 * One way through a room, with its corners rounded off.
 *
 * @param corners from outside the room to the prize.
 */
class NestRoute(val corners: List<BoardSpot>) {
    private val points = evenly(rounded(corners))
    val length: Float = (points.size - 1) * APART

    val end: BoardSpot get() = points.last()

    fun at(distance: Float): BoardSpot {
        val steps = (distance / APART).coerceIn(0f, (points.size - 1).toFloat())
        val index = steps.toInt().coerceAtMost(points.size - 2)
        return between(from = points[index], to = points[index + 1], part = steps - index)
    }

    /** How far along it is closest to [spot]. Null when it never gets within [reach]. */
    fun closestTo(spot: BoardSpot, reach: Float): Float? {
        val index = points.indices.minBy { points[it].distanceTo(spot) }
        return if (points[index].distanceTo(spot) <= reach) index * APART else null
    }

    companion object {
        const val CORNER = 30f
        private const val APART = 4f
        private const val STEPS_IN_A_CORNER = 10

        private fun rounded(corners: List<BoardSpot>): List<BoardSpot> = buildList {
            add(corners.first())
            for ((before, corner, after) in corners.windowed(3)) {
                val start = towards(from = corner, to = before)
                val end = towards(from = corner, to = after)
                for (step in 0..STEPS_IN_A_CORNER) {
                    val part = step.toFloat() / STEPS_IN_A_CORNER
                    add(
                        between(
                            from = between(from = start, to = corner, part = part),
                            to = between(from = corner, to = end, part = part),
                            part = part,
                        ),
                    )
                }
            }
            add(corners.last())
        }

        fun towards(from: BoardSpot, to: BoardSpot): BoardSpot =
            between(from = from, to = to, part = (CORNER / from.distanceTo(to)).coerceAtMost(0.5f))

        private fun between(from: BoardSpot, to: BoardSpot, part: Float) = BoardSpot(
            x = from.x + (to.x - from.x) * part,
            y = from.y + (to.y - from.y) * part,
        )

        // The same distance between every two, so that finding one takes no searching.
        private fun evenly(points: List<BoardSpot>): List<BoardSpot> = buildList {
            add(points.first())
            var walked = 0f
            for ((from, to) in points.zipWithNext()) {
                val apart = hypot(to.x - from.x, to.y - from.y)
                var next = size * APART - walked
                while (next <= apart) {
                    add(between(from = from, to = to, part = next / apart))
                    next = size * APART - walked
                }
                walked += apart
            }
        }
    }
}
