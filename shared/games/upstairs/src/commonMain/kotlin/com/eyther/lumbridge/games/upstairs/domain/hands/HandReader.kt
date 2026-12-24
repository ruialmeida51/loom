package com.eyther.lumbridge.games.upstairs.domain.hands

import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain

private const val WHOLE_RUN = 5
private const val SHORT_RUN = 4
private const val TWO = 2
private const val THREE = 3
private const val FOUR = 4

/** The best hand that [cards] make. There is at least one and there are five at most. */
internal fun readHand(cards: List<CardDomain>, sight: CardSight = CardSight()): HandDomain {
    val alike = cards.groupBy { it.rank }.values.sortedByDescending { it.size }
    val straight = longestRun(cards = cards, sight = sight)
    val flush = sameSuit(cards = cards, sight = sight)
    val largest = alike.first()
    val pairs = alike.filter { it.size >= TWO }
    val fullHouse = largest.size >= THREE && pairs.size >= TWO
    val kind = when {
        largest.size > FOUR && flush.isNotEmpty() -> HandKindDomain.FIVE_THE_SAME
        fullHouse && flush.isNotEmpty() -> HandKindDomain.FULL_FLUSH
        largest.size > FOUR -> HandKindDomain.FIVE_ALIKE
        straight.isNotEmpty() && flush.isNotEmpty() -> HandKindDomain.STRAIGHT_FLUSH
        largest.size == FOUR -> HandKindDomain.FOUR_ALIKE
        fullHouse -> HandKindDomain.FULL_HOUSE
        flush.isNotEmpty() -> HandKindDomain.FLUSH
        straight.isNotEmpty() -> HandKindDomain.STRAIGHT
        largest.size == THREE -> HandKindDomain.THREE_ALIKE
        pairs.size == TWO -> HandKindDomain.TWO_PAIR
        pairs.size == 1 -> HandKindDomain.PAIR
        else -> HandKindDomain.HIGH_CARD
    }
    val part = when (kind) {
        HandKindDomain.HIGH_CARD -> listOf(cards.maxBy { it.rank })
        HandKindDomain.PAIR, HandKindDomain.TWO_PAIR -> pairs.flatten()
        HandKindDomain.THREE_ALIKE, HandKindDomain.FOUR_ALIKE -> largest
        HandKindDomain.STRAIGHT -> straight
        HandKindDomain.FLUSH -> flush
        HandKindDomain.STRAIGHT_FLUSH -> straight + flush
        HandKindDomain.FULL_HOUSE, HandKindDomain.FIVE_ALIKE, HandKindDomain.FULL_FLUSH,
        HandKindDomain.FIVE_THE_SAME -> cards
    }
    val everyone = BendDomain.ALL_COUNT in sight.bends
    return HandDomain(
        kind = kind,
        counted = if (everyone) cards else cards.filter { it in part },
        holds = buildSet {
            if (pairs.isNotEmpty()) add(HandKindDomain.PAIR)
            if (pairs.size >= TWO) add(HandKindDomain.TWO_PAIR)
            if (largest.size >= THREE) add(HandKindDomain.THREE_ALIKE)
            if (largest.size >= FOUR) add(HandKindDomain.FOUR_ALIKE)
            if (straight.isNotEmpty()) add(HandKindDomain.STRAIGHT)
            if (flush.isNotEmpty()) add(HandKindDomain.FLUSH)
        },
    )
}

private fun needed(sight: CardSight) =
    if (BendDomain.FOUR_ARE_ENOUGH in sight.bends) SHORT_RUN else WHOLE_RUN

/** The cards of the largest suit, or none when there are too few. */
private fun sameSuit(cards: List<CardDomain>, sight: CardSight): List<CardDomain> {
    val largest = HeroDomain.entries
        .map { suit -> cards.filter { sight.isSuit(card = it, suit = suit) } }
        .maxBy { it.size }
    return if (largest.size >= needed(sight)) largest else emptyList()
}

/** The cards of the longest run, or none when it is too short. */
private fun longestRun(cards: List<CardDomain>, sight: CardSight): List<CardDomain> {
    val step = if (BendDomain.STRAIGHTS_JUMP in sight.bends) TWO else 1
    val high = runOf(cards = cards, step = step) { it.place }
    val low = runOf(cards = cards, step = step) { if (it == RankDomain.ACE) 1 else it.place }
    val run = if (low.size > high.size) low else high
    return if (run.size >= needed(sight)) cards.filter { it.rank in run } else emptyList()
}

private fun runOf(
    cards: List<CardDomain>,
    step: Int,
    place: (rank: RankDomain) -> Int,
): Set<RankDomain> {
    var longest = emptySet<RankDomain>()
    var run = emptySet<RankDomain>()
    var last: Int? = null
    for (rank in cards.map { it.rank }.distinct().sortedBy(place)) {
        val follows = last != null && place(rank) - last <= step
        run = if (follows) run + rank else setOf(rank)
        if (run.size > longest.size) longest = run
        last = place(rank)
    }
    return longest
}
