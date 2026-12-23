package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain

/** Where the cards are: still to come, in the hand, or used. */
internal class FightHand(deck: List<HeldCardDomain>, private val dice: Dice) {
    private var pile = dice.shuffle(deck)
    private var used = emptyList<HeldCardDomain>()
    var cards = emptyList<HeldCardDomain>()
        private set

    fun draw(count: Int) {
        repeat(count) {
            if (cards.size == StairsTuning.MOST_IN_HAND) return
            if (pile.isEmpty()) {
                pile = dice.shuffle(used)
                used = emptyList()
            }
            val next = pile.lastOrNull() ?: return
            pile = pile.dropLast(1)
            cards = cards + next
        }
    }

    fun take(index: Int): HeldCardDomain {
        val taken = cards[index]
        cards = cards.filterIndexed { other, _ -> other != index }
        return taken
    }

    fun putAway(card: HeldCardDomain) {
        used = used + card
    }

    fun putAllAway() {
        used = used + cards
        cards = emptyList()
    }

    fun binFluff() {
        cards = cards.filterNot { it.card == CardDomain.FLUFF }
        used = used.filterNot { it.card == CardDomain.FLUFF }
    }
}
