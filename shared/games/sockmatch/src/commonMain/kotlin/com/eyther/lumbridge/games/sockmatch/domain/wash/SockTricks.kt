package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockTrickDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import kotlin.math.abs

private const val TIED_ACROSS = 75f
private const val TIED_DOWN = 20f

/** Lets some socks of a load play up. None of them does two things at once. */
internal class SockTricks(private val dice: Dice) {

    fun play(wash: WashDomain, pile: List<SockDomain>): List<SockDomain> {
        val tricks = tricks(wash)
        val fresh = !wash.endless && tricks.any { it.from == wash.number }
        val chance = if (fresh) SockTuning.NEW_TRICK_CHANCE else SockTuning.TRICK_CHANCE
        return tricks.fold(pile) { before, trick ->
            if (trick == SockTrickDomain.TIED) {
                tie(pile = before, chance = chance)
            } else {
                before.map { sock ->
                    if (!sock.isPlain || !dice.chance(chance)) sock else sock.with(trick)
                }
            }
        }
    }

    private fun tricks(wash: WashDomain): List<SockTrickDomain> {
        val all = SockTrickDomain.entries
        if (wash.endless) {
            val known = all.take(1 + wash.loads / SockTuning.ENDLESS_LOADS_PER_TRICK)
            return dice.shuffle(known).take(SockTuning.MOST_TRICKS)
        }
        val first = all.filter { it.from == wash.number }
        return first.ifEmpty {
            dice.shuffle(all.filter { it.from < wash.number }).take(SockTuning.MOST_TRICKS)
        }
    }

    private fun SockDomain.with(trick: SockTrickDomain): SockDomain = when (trick) {
        SockTrickDomain.INSIDE_OUT -> copy(insideOut = true)
        SockTrickDomain.FROZEN -> copy(ice = SockTuning.ICE_FOLDS)
        SockTrickDomain.SHY -> copy(shy = true)
        SockTrickDomain.TIED -> this
    }

    // Two beside each other, so that both can lie free at once.
    private fun tie(pile: List<SockDomain>, chance: Float): List<SockDomain> {
        val ties = mutableMapOf<Int, Int>()
        for (sock in pile) {
            if (!sock.isPlain || sock.id in ties || !dice.chance(chance)) continue
            val other = pile.firstOrNull { it.isPlain && it.id !in ties && it.isBeside(sock) }
            if (other != null) {
                ties[sock.id] = other.id
                ties[other.id] = sock.id
            }
        }
        return pile.map { sock -> sock.copy(tiedTo = ties[sock.id]) }
    }

    private val SockDomain.isPlain: Boolean
        get() = !insideOut && !shy && ice == 0 && tiedTo == null

    private fun SockDomain.isBeside(other: SockDomain): Boolean =
        id != other.id && layer == other.layer &&
            abs(x - other.x) < TIED_ACROSS && abs(y - other.y) < TIED_DOWN
}
