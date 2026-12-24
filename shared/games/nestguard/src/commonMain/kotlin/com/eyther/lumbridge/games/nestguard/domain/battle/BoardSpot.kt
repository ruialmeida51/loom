package com.eyther.lumbridge.games.nestguard.domain.battle

import kotlin.math.hypot

/** A place in the room, in board units. */
data class BoardSpot(val x: Float, val y: Float) {
    fun distanceTo(other: BoardSpot): Float = hypot(other.x - x, other.y - y)
}
