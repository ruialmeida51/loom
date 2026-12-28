package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

/** The free sock that brings a set closest, or null when none is left. */
internal fun WashDomain.bestSock(): SockDomain? {
    val free = pile.filter(::canTake)
    free.firstOrNull { it.rare != null }?.let { return it }
    val started = (line + chair).groupingBy(SockDomain::kind).eachCount()
    val open = free.groupingBy(SockDomain::kind).eachCount()
    return free.maxByOrNull { sock ->
        val begun = started[sock.kind] ?: 0
        val reachable = minOf(SockTuning.SET, begun + (open[sock.kind] ?: 0))
        begun * 10 + reachable * 4 + sock.layer * 0.1f - if (isHiding(sock)) 1 else 0
    }
}
