package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.HelperTuning
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TouchDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

/**
 * A helper at work.
 *
 * @param at the middle of its spot.
 * @param stats with every upgrade counted in.
 */
class NestHelper internal constructor(
    built: BuiltDomain,
    val at: BoardSpot,
    stats: HelperStats,
) {
    var built: BuiltDomain = built
        private set
    var stats: HelperStats = stats
        private set

    // Until the next go.
    var wait: Float = 0f
        internal set

    // From 1, just after a go, down to 0, for the drawing.
    var kick: Float = 0f
        internal set
    var asleepFor: Float = 0f
        internal set

    // Where the beam of a lighthouse points, in radians.
    var angle: Float = 0f
        internal set

    // Where it is raining tea. Null when nothing is close enough.
    var rain: BoardSpot? = null
        internal set
    var doorstop: NestDoorstop? = null
        internal set

    val helper: HelperDomain get() = built.helper
    val way: WayDomain? get() = built.way
    val asleep: Boolean get() = asleepFor > 0

    // Spines and light go up. Steam and brooms stay on the floor, but tea falls on everyone.
    val reachesFlying: Boolean
        get() = when (helper) {
            HelperDomain.MOSS, HelperDomain.WICK -> true
            HelperDomain.PIP -> way == WayDomain.TEA_RAIN
            HelperDomain.BRAM -> way == WayDomain.WHIRL
        }

    val touch: TouchDomain
        get() = when (helper) {
            HelperDomain.MOSS -> TouchDomain.PRICK
            HelperDomain.PIP -> TouchDomain.HEAT
            HelperDomain.WICK -> TouchDomain.LIGHT
            HelperDomain.BRAM -> TouchDomain.PRICK
        }

    // One thorn that size does not care about armour.
    val piercing: Boolean get() = way == WayDomain.BIG_THORN

    // What the next step up costs. Null when there is a choice to make, or nothing left.
    val levelPrice: Int?
        get() = if (built.level == NestTuning.HIGHEST_LEVEL) {
            null
        } else {
            HelperTuning.levelPrice(helper = helper, level = built.level + 1)
        }

    val choosing: Boolean get() = built.level == NestTuning.HIGHEST_LEVEL && way == null

    val worth: Int get() = (built.paid * NestTuning.SOLD_PART).toInt()

    internal fun become(built: BuiltDomain, stats: HelperStats) {
        this.built = built
        this.stats = stats
        wait = 0f
        kick = 1f
    }
}
