package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain

/** A hero at work. [kick] runs from 1 to 0 after each go, for the drawing. */
class NestGuardian(val hero: HeroDomain, spot: SpotDomain) {
    var spot: SpotDomain = spot
        internal set
    var kick: Float = 0f
        internal set
    var charge: Float = 0f
        internal set
    internal var pause: Float = 0f
    internal var goes: Int = 0

    val middle: BoardSpot get() = NestRoad.middle(spot)
}
