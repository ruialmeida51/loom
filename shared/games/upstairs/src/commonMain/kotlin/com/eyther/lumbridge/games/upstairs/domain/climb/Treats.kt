package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

/** Whether [treat] does anything with this many cards [picked]. */
fun ClimbDomain.canUse(treat: TreatDomain, picked: Int): Boolean {
    val finishable = charms.any { it.finish == null }
    return when (val effect = treat.effect) {
        is TreatEffectDomain.FindsCharm -> charms.size < places
        is TreatEffectDomain.DoublesButtons -> buttons > 0
        is TreatEffectDomain.PaysForCharms -> charms.isNotEmpty()
        is TreatEffectDomain.MayFinishCharm, is TreatEffectDomain.Possesses,
        is TreatEffectDomain.MakesSeeThrough -> finishable
        is TreatEffectDomain.GivesHands -> page is StairsPageDomain.Playing
        is TreatEffectDomain.RepeatsLast -> lastTreat != null
        is TreatEffectDomain.GivesTreats, is TreatEffectDomain.Practises,
        is TreatEffectDomain.PractisesAll -> true
        is TreatEffectDomain.MakesTwins -> hand.isNotEmpty() && picked == effect.cards
        // There has to be something left to play.
        is TreatEffectDomain.Removes -> picked in 1..effect.cards && picked < hand.size
        is TreatEffectDomain.Burns -> hand.size > effect.held
        is TreatEffectDomain.DressesUp, is TreatEffectDomain.MakesOneSuit,
        is TreatEffectDomain.MakesOneRank -> hand.isNotEmpty()
        else -> hand.isNotEmpty() && picked in 1..effect.cards
    }
}

/** Uses up [treat] on the cards [picked], in the order they lie. */
internal fun ClimbDomain.used(treat: TreatDomain, picked: List<Int>): ClimbDomain =
    copy(treats = treats - treat).did(treat = treat, picked = picked)

/** Does what [treat] does, wherever it came from. */
internal fun ClimbDomain.did(treat: TreatDomain, picked: List<Int>): ClimbDomain {
    val dice = Dice(luck)
    val after = when (val effect = treat.effect) {
        is TreatEffectDomain.Copies ->
            withCards(cards = List(effect.times) { card(picked.first()) }, areHeld = true)
        is TreatEffectDomain.Removes -> without(picked.toSet())
        is TreatEffectDomain.ChangesSuit -> changed(picked) { it.copy(suit = effect.suit) }
        is TreatEffectDomain.RaisesRank -> changed(picked) { it.copy(rank = it.rank.next) }
        is TreatEffectDomain.MakesTwins -> {
            val first = card(picked.first())
            changed(picked.drop(1)) { first.copy(id = it.id) }
        }
        is TreatEffectDomain.Trims -> changed(picked) { it.copy(trim = effect.trim) }
        is TreatEffectDomain.Seals -> changed(picked) { it.copy(wax = effect.wax) }
        is TreatEffectDomain.FinishesCard -> {
            val finish = dice.pick(FinishDomain.entries - FinishDomain.SEE_THROUGH)
            changed(picked) { it.copy(finish = finish) }
        }
        is TreatEffectDomain.DoublesButtons ->
            copy(buttons = buttons + buttons.coerceAtMost(effect.most))
        is TreatEffectDomain.PaysForCharms ->
            copy(buttons = buttons + charms.sumOf { it.worth }.coerceAtMost(effect.most))
        is TreatEffectDomain.FindsCharm -> withAnyCharm(dice = dice, rarity = effect.rarity)
            .let { if (effect.emptiesPurse) it.copy(buttons = minOf(buttons, 0)) else it }
        is TreatEffectDomain.MayFinishCharm -> if (happens(dice, outOf = effect.chance)) {
            finished(dice = dice, finish = dice.pick(FinishDomain.entries))
        } else {
            this
        }
        is TreatEffectDomain.GivesHands -> copy(hands = hands + effect.hands)
        is TreatEffectDomain.GivesTreats -> {
            val room = (treatPlaces - treats.size).coerceAtLeast(0)
            copy(treats = treats + dice.shuffle(OrdinaryTreats).take(minOf(effect.treats, room)))
        }
        is TreatEffectDomain.Practises -> dice.shuffle(HandKindDomain.entries)
            .filter { !it.secret || it in played }
            .take(effect.kinds)
            .fold(this) { climb, kind -> climb.better(kind = kind, levels = 1) }
        is TreatEffectDomain.PractisesAll -> HandKindDomain.entries
            .fold(this) { climb, kind -> climb.better(kind = kind, levels = 1) }
        is TreatEffectDomain.RepeatsLast -> copy(treats = treats + listOfNotNull(lastTreat))
        is TreatEffectDomain.Possesses -> possessed(dice)
        is TreatEffectDomain.MakesSeeThrough ->
            finished(dice = dice, finish = FinishDomain.SEE_THROUGH)
                .copy(cardsLost = cardsLost + 1)
        is TreatEffectDomain.Burns -> without(dice.shuffle(hand).take(effect.held).toSet())
            .copy(buttons = buttons + effect.buttons)
        is TreatEffectDomain.DressesUp -> {
            val faces = List(effect.faces) {
                dice.anyCard(ranks = Faces).copy(trim = dice.pick(TrimDomain.entries))
            }
            without(setOf(dice.pick(hand))).withCards(cards = faces, areHeld = true)
        }
        is TreatEffectDomain.MakesOneSuit -> {
            val suit = dice.pick(SuitDomain.entries)
            changed(hand) { it.copy(suit = suit) }
        }
        is TreatEffectDomain.MakesOneRank -> {
            val rank = dice.pick(RankDomain.entries)
            changed(hand) { it.copy(rank = rank) }.copy(cardsLost = cardsLost + 1)
        }
    }
    return after.copy(
        luck = dice.seed,
        charms = after.charms.grownBy(listOf(GrowthEventDomain.TREAT_USED)),
        // An echo of an echo would never end.
        lastTreat = if (treat.effect is TreatEffectDomain.RepeatsLast) lastTreat else treat,
    )
}

private val Faces = RankDomain.entries.filter { it.isFace }

private fun ClimbDomain.changed(
    picked: List<Int>,
    change: (card: CardDomain) -> CardDomain,
): ClimbDomain = copy(deck = deck.map { if (it.id in picked) change(it) else it })

private fun ClimbDomain.finished(dice: Dice, finish: FinishDomain): ClimbDomain {
    val chosen = dice.pick(charms.filter { it.finish == null })
    return copy(charms = charms.map { if (it == chosen) it.copy(finish = finish) else it })
}

private fun ClimbDomain.possessed(dice: Dice): ClimbDomain {
    val chosen = dice.pick(charms.filter { it.finish == null })
    return copy(
        charms = charms.filter { it == chosen || it.isStuck }
            .map { if (it == chosen) it.copy(finish = FinishDomain.RAINBOW) else it },
    )
}

private fun ClimbDomain.happens(dice: Dice, outOf: Int): Boolean =
    dice.below(outOf) < if (bends(BendDomain.BETTER_LUCK)) 2 else 1
