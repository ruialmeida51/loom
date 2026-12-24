package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.counting.HandCounter
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

// How many charms fit.
val ClimbDomain.places: Int get() = StairsTuning.hero(hero).places

// How many cards are held on this stair.
val ClimbDomain.handSize: Int
    get() {
        val less = if (rule == RuleDomain.SMALLER_HAND) StairsTuning.SMALLER_HAND else 0
        return StairsTuning.HAND_SIZE + amount(BendDomain.MORE_CARDS) - less
    }

/** Shuffles everything and deals the first hand of the stair the climb is on. */
internal fun ClimbDomain.startStair(): ClimbDomain {
    val rules = StairsTuning.hero(hero)
    val dice = dice(seed = seed, chance = Chance.CARDS, stair = stair)
    val hands = rules.hands + amount(BendDomain.MORE_HANDS)
    val swaps = rules.swaps + amount(BendDomain.MORE_SWAPS)
    return copy(
        score = WholeNumber.Zero,
        hands = if (rule == RuleDomain.TWO_HANDS) StairsTuning.FEWER_HANDS else hands,
        swaps = if (rule == RuleDomain.NO_SWAPS) 0 else swaps,
        hand = emptyList(),
        pile = dice.shuffle(deck.map { it.id }),
        playedHere = emptyList(),
        napping = emptyList(),
        ignored = null,
        page = StairsPageDomain.Playing,
    ).unsettled().drawn()
}

/** Plays the cards [picked], which lie in that order. */
internal fun ClimbDomain.played(picked: List<Int>): Pair<ClimbDomain, CountedHandDomain> {
    val dice = Dice(luck)
    val counted = HandCounter(before = this, cards = picked.map(::card), dice = dice).count()
    val kind = counted.hand.kind
    val toll = if (rule == RuleDomain.TOLL) picked.size else 0
    val taught = deck.map { card ->
        val learned = counted.learned[card.id] ?: 0
        if (learned == 0) card else card.copy(learned = card.learned + learned)
    }
    val after = copy(
        luck = dice.seed,
        deck = taught,
        score = score + counted.score,
        hands = hands - 1,
        hand = hand - picked.toSet(),
        charms = counted.charms,
        buttons = paid(toll) + counted.buttons,
        levels = if (rule == RuleDomain.KINDS_FORGOTTEN) {
            levels + (kind to (level(kind) - 1).coerceAtLeast(1))
        } else {
            levels
        },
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
    val events = listOf(GrowthEventDomain.SWAP)
    return copy(
        swaps = swaps - 1,
        hand = hand - picked.toSet(),
        charms = charms.grownBy(events).shrunkBy(events),
        swappedAway = swappedAway + picked.size,
    ).drawn()
}

/** Takes the cards [gone] out of the deck for good. */
internal fun ClimbDomain.without(gone: Set<Int>): ClimbDomain = if (gone.isEmpty()) {
    this
} else {
    copy(
        deck = deck.filterNot { it.id in gone },
        hand = hand - gone,
        pile = pile - gone,
        charms = charms.grownBy(
            events = listOf(GrowthEventDomain.CARD_GONE),
            times = gone.size,
        ),
    )
}

/** Fills the hand up again, as far as the pile goes. */
internal fun ClimbDomain.drawn(): ClimbDomain {
    val missing = (handSize - hand.size).coerceAtLeast(0)
    return copy(hand = hand + pile.take(missing), pile = pile.drop(missing))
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

// Chooses what this hand has to do without.
private fun ClimbDomain.unsettled(): ClimbDomain {
    val awake = copy(napping = emptyList())
    val dice = Dice(luck)
    return when (val rule = awake.rule) {
        RuleDomain.SUIT_IGNORED -> awake.copy(
            ignored = ignored
                ?: dice(seed = seed, chance = Chance.SUIT, stair = stair).pick(HeroDomain.entries),
        )
        RuleDomain.SUIT_CHANGES -> awake.copy(
            ignored = dice.pick(HeroDomain.entries - setOfNotNull(ignored)),
            luck = dice.seed,
        )
        RuleDomain.CHARM_NAPS, RuleDomain.CHARMS_NAP -> {
            val count = if (rule.last) StairsTuning.CHARMS_NAPPING else 1
            awake.copy(
                napping = dice.shuffle(charms.map { it.charm }).take(count),
                luck = dice.seed,
            )
        }
        else -> awake
    }
}

private fun ClimbDomain.beaten(): ClimbDomain {
    val awake = copy(napping = emptyList())
    val pay = awake.pay()
    val events = buildList {
        add(GrowthEventDomain.STAIR)
        if (here.isBig) add(GrowthEventDomain.BIG_STAIR)
    }
    return awake.copy(
        climbed = climbed + 1,
        charms = charms.grownBy(events).shrunkBy(events),
        page = StairsPageDomain.Paid(pay),
    )
}

private fun ClimbDomain.pay(): PayDomain {
    val charmPay = working().sumOf { charm ->
        val effect = charm.effect
        if (effect is CharmEffectDomain.AfterStair) {
            effect.buttons * when (effect.per) {
                PerDomain.GROWN -> charm.grown
                PerDomain.SWAP_LEFT -> swaps
                else -> 1
            }
        } else {
            0
        }
    }
    return PayDomain(
        stair = here.pay,
        hands = hands * StairsTuning.BUTTONS_PER_HAND,
        interest = (buttons / StairsTuning.INTEREST_PER)
            .coerceIn(0, StairsTuning.MOST_INTEREST),
        charms = charmPay,
    )
}
