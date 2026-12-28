package com.eyther.lumbridge.games.catrunner.domain.run

import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandDomain

private const val LONG_AGO = 9f

/**
 * The cat in the middle of a level. It changes with every step.
 *
 * @param rising how fast it goes up. Negative is down.
 * @param held whether the thumb is on the board, and [swiped] when it went down.
 * @param sincePress seconds, and so are the other times.
 * @param jumpWanted how much longer a press still counts, and [slideWanted] a swipe.
 * @param jumped it went up by itself, and was not thrown.
 * @param dashes it has left before it lands.
 * @param couldDash what it had before the last press, to take that back.
 * @param ledge it stands on, when that is no house.
 * @param climbs a wall it hangs on to.
 */
internal data class EscapingCat(
    var x: Float,
    var height: Float,
    var rising: Float = 0f,
    var onFeet: Boolean = true,
    var held: Boolean = false,
    var swiped: Boolean = false,
    var sincePress: Float = LONG_AGO,
    var jumpWanted: Float = 0f,
    var slideWanted: Float = 0f,
    var jumped: Boolean = false,
    var sinceJump: Float = 0f,
    var sinceEdge: Float = 0f,
    var sinceLanding: Float = LONG_AGO,
    var dashes: Int = 1,
    var couldDash: Int = 1,
    var dashing: Float = 0f,
    var slams: Boolean = false,
    var sliding: Float = 0f,
    var slidFor: Float = 0f,
    var ledge: StandDomain? = null,
    var climbs: StandDomain? = null,
    var safe: Float = 0f,
    var bumped: Float = 0f,
    var power: PowerDomain? = null,
    var powerLeft: Float = 0f,
    var bubble: Boolean = false,
) {
    fun forgetEdge() {
        sinceEdge = LONG_AGO
    }

    companion object {
        const val HALF_WIDTH = 11f
        const val TALL = 26f
        const val LOW = 13f
        const val MIDDLE = 14f
    }
}
