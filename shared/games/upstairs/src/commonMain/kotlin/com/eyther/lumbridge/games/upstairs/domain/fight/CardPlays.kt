package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.effects
import com.eyther.lumbridge.games.upstairs.domain.model.CardEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain

/** Carries out what the cards say. Hits wait in line so they land one by one. */
internal class CardPlays(private val fight: StairsFight, private val dice: Dice) {
    fun play(card: HeldCardDomain, aim: FightFoe) {
        for (effect in card.card.effects) {
            val amount = effect.strength.of(card)
            when (effect) {
                is CardEffectDomain.Hit ->
                    hit(aim = aim, damage = amount, times = effect.times.of(card))
                is CardEffectDomain.HitWithBlock ->
                    hit(aim = aim, damage = fight.block, times = amount)
                is CardEffectDomain.HitPerCard -> hit(
                    aim = aim,
                    damage = StairsTuning.HIT_PER_CARD_PLAYED * fight.playedThisTurn + amount,
                    times = 1,
                )
                is CardEffectDomain.HitEveryone -> inTurn(times = 1) {
                    for (foe in fight.standing) fight.strike(foe = foe, damage = amount)
                }
                is CardEffectDomain.HitAtRandom -> inTurn(effect.times.of(card)) {
                    val foes = fight.standing
                    if (foes.isNotEmpty()) fight.strike(foe = dice.pick(foes), damage = amount)
                }
                is CardEffectDomain.Burn ->
                    fight.waiting += { if (aim.standing) aim.burn += amount }
                is CardEffectDomain.Expose -> fight.waiting += { aim.exposed += amount }
                is CardEffectDomain.BurnEveryone ->
                    for (foe in fight.standing) foe.burn += amount
                is CardEffectDomain.WeakenEveryone ->
                    for (foe in fight.standing) foe.weak += amount
                is CardEffectDomain.MultiplyBurn -> aim.burn *= amount
                is CardEffectDomain.SweepAway -> sweepAway(aim = aim, below = amount)
                is CardEffectDomain.OnYou -> onYou(effect = effect, amount = amount)
            }
        }
    }

    private fun onYou(effect: CardEffectDomain.OnYou, amount: Int) {
        when (effect) {
            is CardEffectDomain.Block -> fight.gainBlock(amount)
            is CardEffectDomain.Draw -> fight.draw(amount)
            is CardEffectDomain.Steam -> fight.steam += amount
            is CardEffectDomain.Thorns -> fight.thorns += amount
            is CardEffectDomain.HitHarder -> fight.strength += amount
            is CardEffectDomain.StartAt -> fight.startsAt = maxOf(fight.startsAt, amount)
            is CardEffectDomain.RaiseMultiplier ->
                fight.raiseMultiplier(to = fight.multiplier + amount)
            is CardEffectDomain.TimesMultiplier ->
                fight.raiseMultiplier(to = fight.multiplier * amount)
            is CardEffectDomain.Repeat -> fight.repeats += amount
            is CardEffectDomain.BinFluff -> fight.hand.binFluff()
            is CardEffectDomain.SwapHand -> {
                val count = fight.cards.size + amount
                fight.hand.putAllAway()
                fight.draw(count)
            }
            is CardEffectDomain.LoseLife -> {
                fight.life = (fight.life - amount).coerceAtLeast(1)
                fight.tell(FightNews.Hurt(damage = amount, foe = null))
            }
        }
    }

    // When the one aimed at has fallen, what is left of the hits goes to the next.
    private fun hit(aim: FightFoe, damage: Int, times: Int) = inTurn(times) {
        val foe = if (aim.standing) aim else fight.standing.firstOrNull()
        if (foe != null) fight.strike(foe = foe, damage = damage)
    }

    private fun inTurn(times: Int, action: () -> Unit) =
        repeat(times + fight.rules.extraHits) { fight.waiting += action }

    private fun sweepAway(aim: FightFoe, below: Int) {
        if (!aim.standing) return
        if (aim.life < below) {
            fight.tell(FightNews.SweptAway(aim))
            fight.fell(aim)
        } else {
            fight.tell(FightNews.Said(FightLineDomain.TOO_BIG_FOR_THE_RUG))
        }
    }
}
