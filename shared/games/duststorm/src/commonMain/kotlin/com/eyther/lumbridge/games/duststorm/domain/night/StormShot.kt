package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.hypot

/**
 * Something thrown.
 *
 * @param weapon what threw it, or null for the fire of a chilli.
 * @param comesBack in how much speed it gains towards where it came from, every second.
 */
class StormShot internal constructor(
    val weapon: StormWeaponDomain?,
    val radius: Float,
    x: Float,
    y: Float,
    internal var speedX: Float,
    internal var speedY: Float,
    internal val harm: Float,
    internal var left: Int,
    internal var life: Float,
    internal val falls: Float = 0f,
    internal val comesBack: Float = 0f,
    internal val spin: Float = 0f,
    internal val splits: Boolean = false,
    turn: Float = 0f,
) {
    private val wayX = speedX
    private val wayY = speedY
    var x: Float = x
        internal set
    var y: Float = y
        internal set

    // In radians.
    var turn: Float = turn
        internal set

    // Those it has been through lately, so it does not hit one twice in a row.
    internal val met = ArrayDeque<StormFoe>()

    internal fun fly(seconds: Float) {
        speedY += falls * seconds
        if (comesBack > 0) turnBack(seconds)
        x += speedX * seconds
        y += speedY * seconds
        life -= seconds
        turn += spin * seconds
    }

    // On its way back it can hit everybody again.
    private fun turnBack(seconds: Float) {
        val pace = hypot(wayX, wayY)
        val before = speedX * wayX + speedY * wayY
        speedX -= wayX / pace * comesBack * seconds
        speedY -= wayY / pace * comesBack * seconds
        if (before > 0 && speedX * wayX + speedY * wayY <= 0) met.clear()
    }
}
