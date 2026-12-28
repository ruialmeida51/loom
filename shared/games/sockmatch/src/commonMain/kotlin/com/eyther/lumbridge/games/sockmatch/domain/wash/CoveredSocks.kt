package com.eyther.lumbridge.games.sockmatch.domain.wash

import com.eyther.lumbridge.games.sockmatch.domain.model.SleepingCatDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import kotlin.math.abs

private const val SOCK_WIDTH = 40f
private const val SOCK_HEIGHT = 46f
private const val CAT_REACH_ACROSS = 58f
private const val CAT_REACH_DOWN = 40f

internal fun coveredSocks(pile: List<SockDomain>, cat: SleepingCatDomain?): Set<Int> =
    pile.filter { sock -> isCovered(sock = sock, pile = pile, cat = cat) }
        // Two that are tied together wait for each other.
        .flatMap { listOfNotNull(it.id, it.tiedTo) }
        .toSet()

private fun isCovered(
    sock: SockDomain,
    pile: List<SockDomain>,
    cat: SleepingCatDomain?,
): Boolean =
    pile.any { other -> other.layer > sock.layer && other.overlaps(sock) } ||
        cat != null && cat.isOn(sock)

private fun SockDomain.overlaps(other: SockDomain): Boolean =
    abs(x - other.x) < SOCK_WIDTH && abs(y - other.y) < SOCK_HEIGHT

private fun SleepingCatDomain.isOn(sock: SockDomain): Boolean =
    abs(x - sock.x) < CAT_REACH_ACROSS && abs(y - sock.y) < CAT_REACH_DOWN
