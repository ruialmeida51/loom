package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.counting.HandCounter
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain

/** Plays the cards [picked], which lie in that order. */
internal fun ClimbDomain.played(picked: List<Int>): Pair<ClimbDomain, CountedHandDomain> {
    val dice = Dice(luck)
    val counted = HandCounter(before = this, cards = picked.map(::card), dice = dice).count()
    val kind = counted.hand.kind
    val toll = if (rule == RuleDomain.TOLL) picked.size else 0
    val forgotten = if (rule == RuleDomain.KINDS_FORGOTTEN) 1 else 0
    val level = (level(kind) + counted.practised - forgotten).coerceAtLeast(1)
    val changed = deck.map { card ->
        val learned = counted.learned[card.id] ?: 0
        val trim = counted.trimmed[card.id] ?: card.trim
        if (learned == 0 && trim == card.trim) {
            card
        } else {
            card.copy(learned = card.learned + learned, trim = trim)
        }
    }
    val after = copy(
        luck = dice.seed,
        deck = changed,
        score = score + counted.score,
        hands = hands - 1,
        hand = hand - picked.toSet(),
        charms = counted.charms,
        buttons = paid(toll) + counted.buttons,
        levels = if (level == level(kind)) levels else levels + (kind to level),
        played = played + (kind to (played[kind] ?: 0) + 1),
        playedHere = playedHere + kind,
        bestHand = maxOf(bestHand, counted.score),
    ).without(counted.broken)
    return after.settled() to counted
}

// Whether cards can be put away for others. With an empty pile there are no others.
val ClimbDomain.canSwap: Boolean get() = swaps > 0 && pile.isNotEmpty()

/** Puts the cards [picked] away for others. */
internal fun ClimbDomain.swapped(picked: List<Int>): ClimbDomain {
    return copy(
        swaps = swaps - 1,
        hand = hand - picked.toSet(),
        charms = charms.shrunkBy(listOf(GrowthEventDomain.SWAP))
            .shrunkBy(events = listOf(GrowthEventDomain.CARD_SWAPPED), times = picked.size),
        swappedAway = swappedAway + picked.size,
    ).withTreats(picked.count { card(it).wax == WaxDomain.PURPLE }).drawn()
}

// Whoever has nothing pays nothing, so the toll never ends a climb.
private fun ClimbDomain.paid(toll: Int): Int =
    if (buttons > 0) (buttons - toll).coerceAtLeast(0) else buttons

// What comes of a hand: the stair is beaten, the climb is over, or there are new cards.
private fun ClimbDomain.settled(): ClimbDomain {
    if (score >= here.target) return beaten()
    val next = if (hands > 0) disturbed().drawn().unsettled() else this
    return when {
        next.hands > 0 && next.hand.isNotEmpty() -> next
        isSaved() -> copy(
            charms = charms.filterNot { it.charm == CharmDomain.TEDDY },
        ).beaten()
        else -> copy(page = StairsPageDomain.Over)
    }
}

private fun ClimbDomain.isSaved(): Boolean {
    // A second one beside it helps no more, and it does not get in the way either.
    val enough = working().map { it.effect }
        .filterIsInstance<CharmEffectDomain.Bends>()
        .filter { it.bend == BendDomain.SECOND_CHANCE }
        .minOfOrNull { it.amount }
    return enough != null && score * WHOLE >= here.target * enough
}

// Some guards take cards out of the hand between two of them.
private fun ClimbDomain.disturbed(): ClimbDomain {
    if (rule != RuleDomain.CARDS_TAKEN) return this
    val dice = Dice(luck)
    val taken = dice.shuffle(hand).take(StairsTuning.CARDS_TAKEN)
    return copy(luck = dice.seed, hand = hand - taken.toSet())
}
