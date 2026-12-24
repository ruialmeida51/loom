package com.eyther.lumbridge.games.upstairs.domain.hands

import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

private const val HIGHEST_SMALL = 5

/**
 * How cards are looked at on this stair.
 *
 * @param bends what charms changed.
 * @param ignored the suit whoever guards the stair does not see.
 */
internal class CardSight(
    val bends: Set<BendDomain> = emptySet(),
    private val rule: RuleDomain? = null,
    private val ignored: HeroDomain? = null,
) {
    /** One that is ignored still makes a hand, but adds nothing to it. */
    fun counts(card: CardDomain): Boolean = when (rule) {
        RuleDomain.SUIT_IGNORED, RuleDomain.SUIT_CHANGES -> ignored == null || card.suit != ignored
        RuleDomain.SMALL_CARDS_ASLEEP -> !isSmall(card)
        else -> true
    }

    fun isFace(card: CardDomain): Boolean =
        card.rank.isFace || BendDomain.ALL_FACES in bends

    fun isSmall(card: CardDomain): Boolean = card.rank.place <= HIGHEST_SMALL

    /** An ace is odd, and a jack is neither. */
    fun isOdd(card: CardDomain): Boolean =
        card.rank == RankDomain.ACE || isNumber(card) && card.rank.place % 2 == 1

    fun isEven(card: CardDomain): Boolean = isNumber(card) && card.rank.place % 2 == 0

    fun isSuit(card: CardDomain, suit: HeroDomain): Boolean =
        card.trim == TrimDomain.PATCHWORK || wash(card.suit) == wash(suit)

    // Moss runs into Pip and Wick into Bram when a charm mixes the wash.
    private fun wash(suit: HeroDomain): HeroDomain = when {
        BendDomain.SUITS_MIX !in bends -> suit
        suit == HeroDomain.PIP -> HeroDomain.MOSS
        suit == HeroDomain.BRAM -> HeroDomain.WICK
        else -> suit
    }

    private fun isNumber(card: CardDomain) = !card.rank.isFace && card.rank != RankDomain.ACE
}
