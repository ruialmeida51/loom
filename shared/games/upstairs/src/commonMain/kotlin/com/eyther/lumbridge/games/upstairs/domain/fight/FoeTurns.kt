package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.plan

/** What the foes do once the turn has ended. */
internal class FoeTurns(private val fight: StairsFight, private val dice: Dice) {
    fun burn(foe: FightFoe) {
        if (!foe.standing || foe.burn == 0) return
        val damage = foe.burn
        foe.life -= damage
        fight.tell(FightNews.Burned(foe = foe, damage = damage))
        if (!fight.rules.has(KeepsakeDomain.GHOST_PEPPER)) {
            foe.burn = (damage * StairsTuning.BURN_LEFT).toInt()
        }
        if (!foe.standing) fight.fell(foe)
    }

    fun move(foe: FightFoe) {
        if (!foe.standing) return
        val move = fight.plan(foe)
        foe.onMoved()
        fight.tell(FightNews.Moved(foe))
        when (move) {
            is FoeMoveDomain.Hit -> repeat(move.times) {
                fight.waiting.addFirst { fight.onHurt(foe = foe, damage = move.damage) }
            }
            is FoeMoveDomain.Block -> foe.block += fight.rules.foeBlock(move.amount)
            is FoeMoveDomain.GetAngry -> {
                foe.anger += fight.rules.foeAnger(move.amount)
                fight.tell(FightNews.GotAngry(foe))
            }
            is FoeMoveDomain.Weaken -> {
                fight.weak += move.turns
                say(FightLineDomain.WEAK)
            }
            is FoeMoveDomain.Stare -> {
                fight.exposed += move.turns
                say(FightLineDomain.WATCHED)
            }
            is FoeMoveDomain.ThrowFluff -> {
                repeat(move.cards) { fight.hand.putAway(HeldCardDomain(CardDomain.FLUFF)) }
                say(FightLineDomain.FLUFF_IN_CARDS)
            }
            is FoeMoveDomain.Inhale -> {
                fight.loseBlock()
                say(FightLineDomain.BLOCK_EATEN)
            }
            is FoeMoveDomain.CopyYou -> {
                foe.block += StairsTuning.COPY_BLOCK +
                    fight.rules.floor * StairsTuning.COPY_BLOCK_PER_FLOOR
                foe.anger += StairsTuning.COPY_ANGER
                say(FightLineDomain.WEARING_YOUR_FACE)
            }
            is FoeMoveDomain.Call -> call(move.foe)
        }
    }

    private fun call(foe: FoeDomain) {
        if (fight.standing.size == StairsTuning.MOST_FOES) return
        fight.foes = fight.standing + fight.rules.newFoe(foe = foe, dice = dice)
        say(FightLineDomain.HAS_FRIENDS)
    }

    private fun say(line: FightLineDomain) = fight.tell(FightNews.Said(line))
}
