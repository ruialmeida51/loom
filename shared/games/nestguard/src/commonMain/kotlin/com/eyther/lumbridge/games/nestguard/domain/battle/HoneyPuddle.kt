package com.eyther.lumbridge.games.nestguard.domain.battle

/** Honey on the path, for as long as it is [left]. */
class HoneyPuddle internal constructor(val at: BoardSpot, val radius: Float, left: Float) {
    var left: Float = left
        internal set
}
