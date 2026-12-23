package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain

/**
 * One bit of dust on its way to the jar.
 *
 * @param step sets each one bobbing in its own time.
 */
class NestFoe(val kind: FoeKindDomain, val fullHealth: Double, val step: Float) {
    var health: Double = fullHealth
        internal set
    var distance: Float = NestRoad.DOOR
        internal set

    // Seconds left of each thing that has been done to it.
    var slowed: Float = 0f
        internal set
    var flash: Float = 0f
        internal set
    var hurtBadly: Float = 0f
        internal set
    internal var marked: Float = 0f
    internal var stopped: Float = 0f
    internal var burning: Float = 0f

    internal var burn: Double = 0.0
    internal var swept: Boolean = false

    val isBoss: Boolean get() = kind == FoeKindDomain.BOSS

    internal fun wear(seconds: Float) {
        slowed = (slowed - seconds).coerceAtLeast(0f)
        flash = (flash - seconds).coerceAtLeast(0f)
        hurtBadly = (hurtBadly - seconds).coerceAtLeast(0f)
        marked = (marked - seconds).coerceAtLeast(0f)
        stopped = (stopped - seconds).coerceAtLeast(0f)
        if (burning > 0) {
            burning -= seconds
            health -= burn * seconds
        }
    }
}
