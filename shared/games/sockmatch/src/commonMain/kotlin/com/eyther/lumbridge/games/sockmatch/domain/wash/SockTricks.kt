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
        val new = if (wash.endless) null else SockTrickDomain.newIn(wash.number)
        val tricks = new?.let(::listOf) ?: known(wash)
        val chance = if (new == null) SockTuning.TRICK_CHANCE else SockTuning.NEW_TRICK_CHANCE
        return tricks.fold(pile) { before, trick ->
            when (trick) {
                SockTrickDomain.TIED -> tie(pile = before, chance = chance)
                SockTrickDomain.INSIDE_OUT ->
                    before.change(chance) { sock -> sock.copy(insideOut = true) }
                SockTrickDomain.FROZEN ->
                    before.change(chance) { sock -> sock.copy(ice = SockTuning.ICE_FOLDS) }
                SockTrickDomain.SHY -> before.change(chance) { sock -> sock.copy(shy = true) }
            }
        }
    }

    private fun List<SockDomain>.change(
        chance: Float,
        change: (sock: SockDomain) -> SockDomain,
    ): List<SockDomain> = map { sock ->
        if (sock.isPlain && dice.chance(chance)) change(sock) else sock
    }

    // Some of those that came before.
    private fun known(wash: WashDomain): List<SockTrickDomain> {
        val all = SockTrickDomain.entries
        val known = if (wash.endless) {
            all.take(1 + wash.loads / SockTuning.ENDLESS_LOADS_PER_TRICK)
        } else {
            all.filter { it.from < wash.number }
        }
        return dice.shuffle(known).take(SockTuning.MOST_TRICKS)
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
