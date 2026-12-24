package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain

/** Whether [treat] does anything with this many cards [picked]. */
fun ClimbDomain.canUse(treat: TreatDomain, picked: Int): Boolean {
    val effect = treat.effect
    return when (effect) {
        is TreatEffectDomain.FindsCharm -> charms.size < places
        is TreatEffectDomain.DoublesButtons -> buttons > 0
        is TreatEffectDomain.GivesHands -> page is StairsPageDomain.Playing
        is TreatEffectDomain.MakesTwins -> isPlaying && picked == effect.cards
        // There has to be something left to play.
        is TreatEffectDomain.Removes ->
            isPlaying && picked in 1..effect.cards && picked < hand.size
        else -> isPlaying && picked in 1..effect.cards
    }
}

private val ClimbDomain.isPlaying: Boolean get() = page is StairsPageDomain.Playing

/** Uses up [treat] on the cards [picked], in the order they lie. */
internal fun ClimbDomain.used(treat: TreatDomain, picked: List<Int>): ClimbDomain {
    val rest = copy(treats = treats - treat)
    return when (val effect = treat.effect) {
        is TreatEffectDomain.Copies -> rest.withCopyOf(card(picked.first()))
        is TreatEffectDomain.Removes -> rest.without(picked.toSet())
        is TreatEffectDomain.ChangesSuit ->
            rest.changed(picked) { it.copy(suit = effect.suit) }
        is TreatEffectDomain.RaisesRank ->
            rest.changed(picked) { it.copy(rank = it.rank.next) }
        is TreatEffectDomain.MakesTwins -> {
            val first = card(picked.first())
            rest.changed(picked.drop(1)) { first.copy(id = it.id) }
        }
        is TreatEffectDomain.Trims -> rest.changed(picked) { it.copy(trim = effect.trim) }
        is TreatEffectDomain.DoublesButtons ->
            rest.copy(buttons = buttons + buttons.coerceAtMost(effect.most))
        is TreatEffectDomain.FindsCharm -> {
            val dice = Dice(luck)
            rest.withAnyCharm(dice).copy(luck = dice.seed)
        }
        is TreatEffectDomain.GivesHands -> rest.copy(hands = hands + effect.hands)
    }
}

private fun ClimbDomain.changed(
    picked: List<Int>,
    change: (card: CardDomain) -> CardDomain,
): ClimbDomain = copy(deck = deck.map { if (it.id in picked) change(it) else it })

private fun ClimbDomain.withCopyOf(card: CardDomain): ClimbDomain {
    val id = deck.maxOf { it.id } + 1
    return copy(deck = deck + card.copy(id = id), hand = hand + id)
}
