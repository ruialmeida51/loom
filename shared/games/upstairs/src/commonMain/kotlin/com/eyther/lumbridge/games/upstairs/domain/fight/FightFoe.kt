package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.domain.plan

/** One foe in a fight, as it stands now. */
class FightFoe internal constructor(
    val foe: FoeDomain,
    val mostLife: Int,
    exposed: Int,
    private var turn: Int,
) {
    var life = mostLife
        internal set
    var block = 0
        internal set
    var burn = 0
        internal set
    var weak = 0
        internal set
    var exposed = exposed
        internal set
    var anger = 0
        internal set

    val standing: Boolean get() = life > 0
    internal val move: FoeMoveDomain get() = foe.plan[turn % foe.plan.size]

    internal fun onMoved() {
        turn++
    }

    internal fun onTurnOver() {
        weak = (weak - 1).coerceAtLeast(0)
        exposed = (exposed - 1).coerceAtLeast(0)
    }
}
