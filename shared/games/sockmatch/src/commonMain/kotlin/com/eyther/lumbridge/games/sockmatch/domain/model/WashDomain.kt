package com.eyther.lumbridge.games.sockmatch.domain.model

import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.wash.coveredSocks

/**
 * A pile being folded.
 *
 * @param seed where the luck has got to.
 * @param line socks on the pegs, each beside its own kind.
 * @param chair socks a full line sent away. They still count.
 * @param hung ids of the socks taken, for undo.
 * @param sinceFold how many socks were taken since the last set.
 * @param fullLines how often the chair had to help.
 * @param taken how many taps took something, for the shy ones.
 * @param rare the odd sock somewhere in it.
 */
data class WashDomain(
    val number: Int,
    val endless: Boolean,
    val seed: Int,
    val pile: List<SockDomain> = emptyList(),
    val line: List<SockDomain> = emptyList(),
    val chair: List<SockDomain> = emptyList(),
    val hung: List<Int> = emptyList(),
    val nextId: Int = 0,
    val loads: Int = 0,
    val cat: SleepingCatDomain? = null,
    val helpers: Map<SockHelperDomain, Int> =
        SockHelperDomain.entries.associateWith { SockTuning.FIRST_HELPERS },
    val folds: Int = 0,
    val streak: Int = 0,
    val sinceFold: Int = SockTuning.NEAT_WITHIN_SOCKS,
    val points: Int = 0,
    val buttons: Int = 0,
    val fullLines: Int = 0,
    val taken: Int = 0,
    val rare: RareSockDomain? = null,
) {
    // Every third wash has a shorter line, and nowhere to put what does not fit.
    val limited: Boolean get() = !endless && SockTuning.isLimited(number)
    val pegs: Int get() = if (limited) SockTuning.LIMITED_PEGS else SockTuning.PEGS

    val lost: Boolean get() = limited && line.size >= pegs

    val multiplier: Int
        get() = (1 + streak / SockTuning.STREAK_PER_MULTIPLIER)
            .coerceAtMost(SockTuning.HIGHEST_MULTIPLIER)

    // Nobody has taken anything yet.
    val untouched: Boolean get() = taken == 0 && folds == 0 && line.isEmpty()

    val finished: Boolean
        get() = !endless && pile.isEmpty() && line.isEmpty() && chair.isEmpty()

    // From 0 to 1. In the endless pile it is the way to the next helper.
    val part: Float
        get() = if (endless) {
            folds % SockTuning.FOLDS_PER_HELPER / SockTuning.FOLDS_PER_HELPER.toFloat()
        } else {
            1f - pile.size / (pile.size + line.size + chair.size + folds * SockTuning.SET)
                .coerceAtLeast(1).toFloat()
        }

    // Ids of the socks with something on top of them.
    val covered: Set<Int> by lazy { coveredSocks(pile = pile, cat = cat) }

    fun isHiding(sock: SockDomain): Boolean =
        sock.insideOut || sock.shy && (taken + sock.id) % SockTuning.SHY_EVERY != 0

    fun canTake(sock: SockDomain): Boolean = sock.ice == 0 && sock.id !in covered
}
