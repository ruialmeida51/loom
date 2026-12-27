package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain

/** Something in the dark that has noticed the hero. */
class StormFoe internal constructor(
    val kind: StormKindDomain,
    val company: StormCompanyDomain,
    val boss: StormBossDomain?,
    val crowned: Boolean,
    val mostLife: Float,
    internal val radius: Float,
    internal val speed: Float,
    internal val harm: Float,
    x: Float,
    y: Float,
    way: StormWay = StormWay.Still,
) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var life: Float = mostLife
        internal set
    var age: Float = 0f
        internal set

    // Where it goes. A runner never changes its mind.
    var way: StormWay = way
        internal set

    // Where a boss is about to run. Null while it only walks.
    var aim: StormWay? = null
        internal set
    internal var hurtLeft = 0f
    internal var slowLeft = 0f
    internal var stoppedLeft = 0f
    internal var pushX = 0f
    internal var pushY = 0f
    internal var chargeIn = 3f
    internal var throwIn = 2f

    // Ducks and the robot touch without stopping, so each has to wait before it hurts again.
    internal var duckedUntil = 0f
    internal var bumpedUntil = 0f
    val hurt: Boolean get() = hurtLeft > 0
    val stopped: Boolean get() = stoppedLeft > 0
    val charging: Boolean get() = aim != null && chargeIn <= 0
    internal val alive: Boolean get() = life > 0

    // Big things are harder to push.
    internal val lightness: Float
        get() = when {
            boss != null -> 0.05f
            crowned -> 0.25f
            kind == StormKindDomain.WALL -> 0.15f
            else -> 1f
        }
}
