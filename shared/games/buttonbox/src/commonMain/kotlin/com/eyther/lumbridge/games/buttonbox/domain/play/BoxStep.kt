package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain

/** One thing the board shows after a move, with how everything lies once it is done. */
sealed interface BoxStep {
    val round: BoxRoundDomain

    data class Swapped(
        override val round: BoxRoundDomain,
        val from: BoxCellDomain,
        val to: BoxCellDomain,
    ) : BoxStep

    /** Nothing matched, so both go back. */
    data class Refused(
        override val round: BoxRoundDomain,
        val from: BoxCellDomain,
        val to: BoxCellDomain,
    ) : BoxStep

    /**
     * Buttons came off.
     *
     * @param chain how many times in a row this move has cleared something.
     */
    data class Cleared(
        override val round: BoxRoundDomain,
        val cells: Set<BoxCellDomain>,
        val blasts: List<BoxBlast>,
        val points: Int,
        val chain: Int,
    ) : BoxStep

    /** Keys reached the bottom and left the box. */
    data class KeysOut(
        override val round: BoxRoundDomain,
        val cells: List<BoxCellDomain>,
    ) : BoxStep

    data class Fell(override val round: BoxRoundDomain) : BoxStep

    /** The moths hopped, or a knot or a key is there that was not. */
    data class Fluttered(override val round: BoxRoundDomain) : BoxStep

    /** The moth queen is somewhere else now. */
    data class BossMoved(override val round: BoxRoundDomain) : BoxStep

    /** A jar is full, and a tool is the present for it. */
    data class JarFilled(override val round: BoxRoundDomain, val at: BoxCellDomain) : BoxStep

    /** No move was left, so everything was shaken. */
    data class Shaken(override val round: BoxRoundDomain) : BoxStep
}
