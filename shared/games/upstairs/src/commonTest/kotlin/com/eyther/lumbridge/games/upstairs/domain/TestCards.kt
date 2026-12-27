package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.played
import com.eyther.lumbridge.games.upstairs.domain.climb.stairAt
import com.eyther.lumbridge.games.upstairs.domain.climb.startStair
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain

private const val RANKS = "23456789TJQKA"
private const val SUITS = "MPWB"

/** Cards such as 7M for the seven of Moss, with T for a ten. */
internal fun cards(text: String): List<CardDomain> =
    text.split(' ').filter { it.isNotEmpty() }.mapIndexed { id, card ->
        CardDomain(
            id = id,
            rank = RankDomain.entries[RANKS.indexOf(card[0])],
            suit = SuitDomain.entries[SUITS.indexOf(card[1])],
        )
    }

/** A climb whose first stair has begun. */
internal fun dealtClimb(hero: HeroDomain, seed: Int): ClimbDomain =
    newClimb(hero = hero, seed = seed).startStair()

/** A climb on its first stair that holds just these cards. The first [plays] of them go down. */
internal fun climbWith(plays: String, holds: String = ""): ClimbDomain {
    val hand = cards("$plays $holds")
    val climb = dealtClimb(hero = HeroDomain.MOSS, seed = 1)
    val others = climb.deck.map { it.copy(id = it.id + hand.size) }
    return climb.copy(
        deck = hand + others,
        firstDeck = hand.size + others.size,
        hand = hand.map { it.id },
        pile = others.map { it.id },
    )
}

internal fun ClimbDomain.with(vararg charms: CharmDomain): ClimbDomain =
    copy(charms = charms.map { OwnedCharmDomain(charm = it, grown = it.rules.starts) })

/** The same climb on the first big stair that has [rule]. */
internal fun ClimbDomain.under(rule: RuleDomain): ClimbDomain {
    val stair: StairDomain = (1..MOST_STAIRS).asSequence()
        .map { stairAt(seed = seed, number = it) }
        .first { it.rule == rule }
    return copy(stair = stair.number)
}

/** The same climb with its card [id] changed. */
internal fun ClimbDomain.changed(
    id: Int,
    change: (card: CardDomain) -> CardDomain,
): ClimbDomain = copy(deck = deck.map { if (it.id == id) change(it) else it })

internal fun ClimbDomain.playedFirst(count: Int): Pair<ClimbDomain, CountedHandDomain> =
    played(hand.take(count))

/** What the first [count] cards of the hand come to. */
internal fun ClimbDomain.scoreOf(count: Int): String =
    playedFirst(count).second.score.toString()

private const val MOST_STAIRS = 400
