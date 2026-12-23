package com.eyther.lumbridge.games.sockmatch.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockWash

/** Washes on its own, tapping at random or taking what brings a set closest. */
internal class SockBot(val wash: SockWash, private val careful: Boolean) {
    private val luck = Dice(seed = wash.wash.seed + 1)

    var mostInPile = 0
        private set
    var mostOnChair = 0
        private set

    /** Taps until the wash is finished, stuck or out of [taps]. */
    fun play(taps: Int) {
        repeat(taps) {
            val free = wash.wash.pile.filter { it.id !in wash.wash.covered }
            if (free.isEmpty()) return
            val sock = if (careful) best(free) else luck.pick(free)
            wash.onTaken(sock.id)
            mostInPile = maxOf(mostInPile, wash.wash.pile.size)
            mostOnChair = maxOf(mostOnChair, wash.wash.chair.size)
        }
    }

    private fun best(free: List<SockDomain>): SockDomain {
        val started = (wash.wash.line + wash.wash.chair).groupingBy(SockDomain::kind).eachCount()
        val open = free.groupingBy(SockDomain::kind).eachCount()
        return free.maxBy { sock ->
            val begun = started[sock.kind] ?: 0
            val reachable = minOf(SockTuning.SET, begun + (open[sock.kind] ?: 0))
            begun * 10 + reachable * 4 + sock.layer * 0.1f - if (sock.insideOut) 1 else 0
        }
    }
}
