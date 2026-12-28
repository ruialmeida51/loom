package com.eyther.lumbridge.games.buttonbox.domain.model

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard

/**
 * A drawer, or the bottomless box, as it lies now.
 *
 * @param drawer null in the bottomless box.
 * @param left how much of each goal is still to do.
 * @param buttons how many have been cleared.
 * @param nextId for the next thing to fall in.
 * @param luck where the dice carry on from.
 */
data class BoxRoundDomain(
    val drawer: BoxDrawerDomain?,
    val board: BoxBoard,
    val left: List<Int>,
    val nextId: Int,
    val luck: Int,
    val swaps: Int = 0,
    val points: Int = 0,
    val buttons: Int = 0,
) {
    val finished: Boolean get() = drawer != null && left.all { it == 0 }

    // The swaps ran out first. Nothing is lost: the drawer opens again.
    val ranOut: Boolean get() = !finished && swapsLeft == 0
    val swapsLeft: Int? get() = drawer?.limit?.let { limit -> (limit - swaps).coerceAtLeast(0) }
    val jars: Int get() = buttons / BoxTuning.JAR
    val theme: BoxThemeDomain get() = drawer?.theme ?: BoxThemeDomain.at(jars)
    val spools: Int get() = drawer?.let { BoxTuning.spools(swaps = swaps, par = it.par) } ?: 0
}
