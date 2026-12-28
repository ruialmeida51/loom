package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * Shuffles everything and deals the first hand of the stair the climb is on.
 *
 * @param isFirstHand it is anybody's very first hand, so there is something good in it.
 */
internal fun ClimbDomain.startStair(isFirstHand: Boolean = false): ClimbDomain {
    val dice = dice(seed = seed, chance = Chance.CARDS, stair = stair)
    val extra = waiting.count { it == ShortcutDomain.MORE_CARDS } * StairsTuning.SHORTCUT_CARDS
    return copy(
        score = WholeNumber.Zero,
        hands = if (rule == RuleDomain.TWO_HANDS) StairsTuning.FEWER_HANDS else handsAStair,
        swaps = if (rule == RuleDomain.NO_SWAPS) 0 else swapsAStair,
        hand = emptyList(),
        pile = if (isFirstHand) pile(dice).withFirstHand(deck) else pile(dice),
        playedHere = emptyList(),
        napping = emptyList(),
        ignored = null,
        cardsMore = extra,
        waiting = waiting - setOf(ShortcutDomain.MORE_CARDS),
        page = StairsPageDomain.Playing,
    ).withTreats(treatsBrought()).unsettled().drawn()
}

private fun ClimbDomain.pile(dice: Dice): List<Int> = dice.shuffle(deck.map { it.id })

// Two pairs that somebody finds, and nothing better.
private fun List<Int>.withFirstHand(deck: List<CardDomain>): List<Int> {
    val first = StairsTuning.FirstHand.mapNotNull { (rank, suit) ->
        deck.find { it.rank == rank && it.suit == suit }?.id
    }
    return first + (this - first.toSet())
}

/** Deals a hand that a treat out of a parcel can be used on. */
internal fun ClimbDomain.dealtForParcel(): ClimbDomain {
    val dice = Dice(luck)
    val pile = dice.shuffle(deck.map { it.id })
    return copy(luck = dice.seed, hand = emptyList(), pile = pile).drawn()
}

/** Fills the hand up again, as far as the pile goes. */
internal fun ClimbDomain.drawn(): ClimbDomain {
    val missing = (handSize - hand.size).coerceAtLeast(0)
    return copy(hand = hand + pile.take(missing), pile = pile.drop(missing))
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

/** Puts [cards] in the deck for good, and in the hand when they [areHeld]. */
internal fun ClimbDomain.withCards(cards: List<CardDomain>, areHeld: Boolean): ClimbDomain {
    val first = deck.maxOf { it.id } + 1
    val added = cards.mapIndexed { index, card -> card.copy(id = first + index) }
    return copy(
        deck = deck + added,
        hand = if (areHeld) hand + added.map { it.id } else hand,
        charms = charms.grownBy(
            events = listOf(GrowthEventDomain.CARD_ADDED),
            times = added.size,
        ),
    )
}

/** Any [count] treats, as far as there is room for them. */
internal fun ClimbDomain.withTreats(count: Int): ClimbDomain {
    if (count == 0 || treats.size >= treatPlaces) return this
    val dice = Dice(luck)
    return withTreats(count = count, dice = dice).copy(luck = dice.seed)
}

/** The same for whoever rolls more than this. What is left of the [dice] is theirs to keep. */
internal fun ClimbDomain.withTreats(count: Int, dice: Dice): ClimbDomain {
    val room = (treatPlaces - treats.size).coerceIn(0, count)
    return copy(treats = treats + dice.shuffle(OrdinaryTreats).take(room))
}

internal val OrdinaryTreats = TreatDomain.entries.filterNot { it.isGhostly }

internal val GhostNotes = TreatDomain.entries.filter { it.isGhostly }

/** Chooses what this hand has to do without. */
internal fun ClimbDomain.unsettled(): ClimbDomain {
    val awake = copy(napping = emptyList())
    val dice = Dice(luck)
    return when (val rule = awake.rule) {
        RuleDomain.SUIT_IGNORED -> awake.copy(
            ignored = ignored
                ?: dice(seed = seed, chance = Chance.SUIT, stair = stair).pick(SuitDomain.entries),
        )
        RuleDomain.SUIT_CHANGES -> awake.copy(
            ignored = dice.pick(SuitDomain.entries - setOfNotNull(ignored)),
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

private fun ClimbDomain.treatsBrought(): Int = working().sumOf { charm ->
    val effect = charm.effect
    if (effect is CharmEffectDomain.BringsTreats) effect.treats else 0
}
