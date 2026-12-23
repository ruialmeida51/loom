package com.eyther.lumbridge.games.shedwar.domain.battle

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain

/** @param at how far from your door, whichever side they are on. */
class Fighter internal constructor(
    val kind: FighterDomain,
    val side: SideDomain,
    var at: Float,
) {
    private val tuning = ShedTuning.role(kind.role)
    private val power = ShedTuning.power(kind.age)
    val mostLife = tuning.life * power
    var life = mostLife
        internal set
    internal val hit = tuning.hit * power
    internal val range = tuning.range
    internal val speed = tuning.speed
    internal val rest = tuning.seconds
    internal var untilHit = 0f
    internal var frightFor = 0f

    // Which way they walk when nothing frightens them.
    val ahead: Float = if (side == SideDomain.YOU) 1f else -1f
    val standing: Boolean get() = life > 0
    val frightened: Boolean get() = frightFor > 0

    internal fun distance(other: Fighter): Float = (other.at - at) * ahead
}
