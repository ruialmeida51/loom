package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import kotlinx.datetime.LocalDate

/**
 * Everything about one climb, down to the order of the cards that are still to come.
 *
 * @param luck where chance has got to.
 * @param stair the one being climbed, or the last one that was. The first is 1.
 * @param climbed how many are behind.
 * @param deck every card there is, wherever it is now.
 * @param hand ids of the cards held.
 * @param pile ids of the cards still to come, the next one first.
 * @param levels how well each kind of hand is practised. One that is not here is at 1.
 * @param played how often each kind was played.
 * @param playedHere the kinds played on this stair, in order.
 * @param napping charms that do nothing until the next hand.
 * @param ignored the suit that does not count now.
 * @param locked charms nobody has found yet, so they are never for sale.
 * @param sneaks how many stairs were sneaked past.
 * @param alterations building work done so far.
 * @param onSale the alterations that can be had on this floor.
 * @param waiting what was found on the way and has not had its moment yet.
 * @param cardsLost how many fewer cards are held for the rest of the climb.
 * @param cardsMore how many more are held on this stair alone.
 * @param rulesPassed how many rules the big stair of this floor has had before.
 * @param hasComplained about whoever guards the big stair of this floor.
 * @param lastTreat the treat that was used before.
 * @param day null unless it is the climb of that day.
 */
data class ClimbDomain(
    val hero: HeroDomain,
    val seed: Int,
    val luck: Int,
    val deck: List<CardDomain>,
    val firstDeck: Int,
    val stair: Int = 1,
    val climbed: Int = 0,
    val score: WholeNumber = WholeNumber.Zero,
    val hands: Int = 0,
    val swaps: Int = 0,
    val hand: List<Int> = emptyList(),
    val pile: List<Int> = emptyList(),
    val charms: List<OwnedCharmDomain> = emptyList(),
    val treats: List<TreatDomain> = emptyList(),
    val buttons: Int = 0,
    val levels: Map<HandKindDomain, Int> = emptyMap(),
    val played: Map<HandKindDomain, Int> = emptyMap(),
    val playedHere: List<HandKindDomain> = emptyList(),
    val napping: List<CharmDomain> = emptyList(),
    val ignored: SuitDomain? = null,
    val locked: Set<CharmDomain> = emptySet(),
    val swappedAway: Int = 0,
    val sneaks: Int = 0,
    val trouble: TroubleDomain = TroubleDomain.NONE,
    val alterations: Set<AlterationDomain> = emptySet(),
    val onSale: List<AlterationDomain> = emptyList(),
    val waiting: List<ShortcutDomain> = emptyList(),
    val cardsLost: Int = 0,
    val cardsMore: Int = 0,
    val rulesPassed: Int = 0,
    val hasComplained: Boolean = false,
    val lastTreat: TreatDomain? = null,
    val bestHand: WholeNumber = WholeNumber.Zero,
    val endless: Boolean = false,
    val day: LocalDate? = null,
    val page: StairsPageDomain = StairsPageDomain.Choosing,
) {
    val handsPlayed: Int get() = played.values.sum()

    // A secret kind is only taught to somebody who has played it.
    fun canPractise(kind: HandKindDomain): Boolean = !kind.secret || kind in played

    fun level(kind: HandKindDomain): Int = levels[kind] ?: 1

    fun card(id: Int): CardDomain = deck.first { it.id == id }

    fun has(charm: CharmDomain): Boolean = charms.any { it.charm == charm }

    fun has(alteration: AlterationDomain): Boolean = alteration in alterations
}
