package com.eyther.lumbridge.games.nestguard.domain.battle

/**
 * The path through one room and where helpers can stand.
 *
 * @param entrances where dust comes in, each with the ways it can go from there.
 */
class NestMap(val entrances: List<List<NestRoute>>, val spots: List<BoardSpot>) {
    val routes: List<NestRoute> = entrances.flatten()

    val end: BoardSpot get() = routes.first().end

    /** Which spot a finger at [at] means, or null when it is on none of them. */
    fun spotAt(at: BoardSpot): Int? {
        val nearest = spots.indices.minBy { spots[it].distanceTo(at) }
        return if (spots[nearest].distanceTo(at) <= TOUCH) nearest else null
    }

    /** The place on the path that is closest to [at]. */
    fun onPath(at: BoardSpot): BoardSpot = routes
        .map { route -> route.at(route.closestTo(spot = at, reach = Float.MAX_VALUE) ?: 0f) }
        .minBy { place -> place.distanceTo(at) }

    companion object {
        const val WIDTH = 390f
        const val HEIGHT = 560f

        // Half of what a finger needs, on the smallest phone. Two spots are never closer.
        const val TOUCH = 34f
    }
}
