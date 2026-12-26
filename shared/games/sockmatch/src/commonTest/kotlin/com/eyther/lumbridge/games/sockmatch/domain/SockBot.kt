package com.eyther.lumbridge.games.sockmatch.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.sockmatch.domain.wash.SockWash
import com.eyther.lumbridge.games.sockmatch.domain.wash.bestSock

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
            val best = wash.wash.bestSock() ?: return
            val sock = if (careful) {
                best
            } else {
                luck.pick(wash.wash.pile.filter { it.id !in wash.wash.covered })
            }
            wash.onTaken(sock.id)
            mostInPile = maxOf(mostInPile, wash.wash.pile.size)
            mostOnChair = maxOf(mostOnChair, wash.wash.chair.size)
        }
    }
}
