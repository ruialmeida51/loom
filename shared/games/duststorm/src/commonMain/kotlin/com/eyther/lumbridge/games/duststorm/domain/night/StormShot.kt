package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

/** Something thrown. */
class StormShot internal constructor(
    val weapon: StormWeaponDomain,
    val radius: Float,
    x: Float,
    y: Float,
    internal var speedX: Float,
    internal var speedY: Float,
    internal val harm: Float,
    internal var left: Int,
    internal var life: Float,
    internal val falls: Float = 0f,
    internal val spin: Float = 0f,
    internal val splits: Boolean = false,
    turn: Float = 0f,
) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set

    // In radians.
    var turn: Float = turn
        internal set

    // Those it has been through lately, so it does not hit one twice in a row.
    internal val met = ArrayDeque<StormFoe>()
}
