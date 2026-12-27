package com.eyther.lumbridge.games.duststorm.domain.night

/** The vacuum cleaner. It finds its own way, and its own victims. */
class StormRobot internal constructor(x: Float, y: Float) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var turnsLeft: Boolean = false
        internal set
    internal var target: StormFoe? = null
}
