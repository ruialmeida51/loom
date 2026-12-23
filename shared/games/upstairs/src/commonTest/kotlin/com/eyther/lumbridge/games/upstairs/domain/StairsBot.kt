package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WareDomain

// How much the bot likes each card when it is offered. The rest are worth 3.
private val Liked = mapOf(
    CardDomain.SPOTLIGHT to 9,
    CardDomain.KETTLE_SONG to 9,
    CardDomain.GROW to 7,
    CardDomain.BOIL_OVER to 7,
    CardDomain.BULB to 7,
    CardDomain.ODD_PAIR to 7,
    CardDomain.LONG_STARE to 7,
    CardDomain.TERRIBLE_IDEA to 6,
    CardDomain.NEEDLES to 6,
    CardDomain.BROOMSTICK to 6,
    CardDomain.CLEANING_SPREE to 6,
    CardDomain.DAZZLE to 6,
    CardDomain.CACTUS_HUG to 5,
    CardDomain.SECOND_CUP to 5,
    CardDomain.THORNS to 5,
    CardDomain.SWISH to 5,
    CardDomain.SHADE to 5,
    CardDomain.UNDER_THE_RUG to 5,
    CardDomain.POUR to 5,
)

/** A careful player: blocks what is coming, chains colours and picks the kinder doors. */
internal class StairsBot(val climb: StairsClimb) {
    var stuck = false
        private set

    /** Climbs until it is over, or until [enough]. */
    fun play(enough: (climb: StairsClimb) -> Boolean = { false }) {
        repeat(MOST_PAGES) {
            if (climb.page is StairsPageDomain.Over || enough(climb)) return
            turnPage()
        }
        stuck = true
    }

    private fun turnPage() {
        val now = climb.climb
        when (val page = climb.page) {
            is StairsPageDomain.Doors -> climb.onDoor(bestLane(now))
            is StairsPageDomain.Fight -> fight()
            is StairsPageDomain.Reward -> {
                val best = page.cards.maxBy(::liking)
                val wanted = liking(best) > 5 || now.deck.size < 13
                climb.onRewardTaken(if (wanted) best else null)
            }
            is StairsPageDomain.Find -> climb.onFound(page.keepsakes.first())
            is StairsPageDomain.Odd -> climb.onChosen(if (now.life > 25) 0 else 1)
            is StairsPageDomain.Tea ->
                if (now.life < now.mostLife * 0.7f) climb.onTeaDrunk() else climb.onSharpenOpened()
            is StairsPageDomain.Workbench -> climb.onSharpenOpened()
            is StairsPageDomain.Sharpen -> sharpen(now)
            is StairsPageDomain.LoseCard -> climb.onCardLost(worst(now))
            is StairsPageDomain.SwapTable -> {
                page.items.forEachIndexed { index, item ->
                    if (wants(item.ware)) climb.onBought(index)
                }
                climb.onRoomLeft()
            }
            is StairsPageDomain.TopOfTheStairs -> climb.onKeptGoing()
            is StairsPageDomain.Over -> Unit
        }
    }

    private fun fight() {
        val fight = climb.fight ?: return
        repeat(MOST_STEPS) {
            while (fight.step()) Unit
            if (fight.result != null) {
                climb.onFightOver()
                return
            }
            val best = fight.cards.indices
                .filter { fight.cost(fight.cards[it]) <= fight.steam }
                .maxByOrNull { worth(fight = fight, card = fight.cards[it]) }
            val play = best != null && worth(fight = fight, card = fight.cards[best]) > 0.2f
            if (!play || !fight.onPlayed(best)) fight.onTurnEnded()
        }
        error("A fight never ended against ${fight.foes.map(FightFoe::foe)}")
    }

    private fun worth(fight: StairsFight, card: HeldCardDomain): Float {
        val chained = card.card.suit == fight.lastSuit
        val cost = fight.cost(card)
        var worth = if (chained) 3f else 0f
        for (effect in card.card.effects) worth += worth(fight, card, effect)
        if (cost == 0) worth += 2
        return worth / if (cost == 0) 0.6f else cost.toFloat()
    }

    private fun worth(
        fight: StairsFight,
        card: HeldCardDomain,
        effect: CardEffectDomain,
    ): Float {
        val amount = effect.strength.of(card)
        val chained = card.card.suit == fight.lastSuit
        val multiplier = (fight.multiplier + if (chained) 1 else 0) * 0.9f
        val uncovered = (coming(fight) - fight.block).coerceAtLeast(0)
        val foes = fight.standing.size
        val spare = fight.steam - fight.cost(card)
        val easiest = fight.easiest()
        return when (effect) {
            is CardEffectDomain.Hit -> amount * effect.times.of(card) * multiplier
            is CardEffectDomain.HitEveryone -> amount * foes * multiplier
            is CardEffectDomain.HitAtRandom -> amount * effect.times.of(card) * multiplier
            is CardEffectDomain.HitWithBlock -> fight.block * amount * multiplier
            is CardEffectDomain.HitPerCard ->
                (3 * (fight.playedThisTurn + 1) + amount) * multiplier
            is CardEffectDomain.Block ->
                minOf(amount, uncovered) * if (fight.life < 30) 2.4f else 1.5f
            is CardEffectDomain.Burn, is CardEffectDomain.BurnEveryone -> amount * 2.5f
            is CardEffectDomain.MultiplyBurn -> (easiest?.burn ?: 0) * amount.toFloat()
            is CardEffectDomain.WeakenEveryone -> uncovered * 0.3f * foes
            is CardEffectDomain.Expose -> 6f
            is CardEffectDomain.Draw -> amount * 4f
            is CardEffectDomain.RaiseMultiplier ->
                if (fight.steam > 0 && fight.cards.size > 1) 14f else 0f
            is CardEffectDomain.TimesMultiplier -> if (spare > 0) fight.multiplier * 9f else 1f
            is CardEffectDomain.HitHarder -> 14f
            is CardEffectDomain.StartAt -> 16f
            is CardEffectDomain.Steam -> if (fight.life > 20) 12f else 0f
            is CardEffectDomain.Thorns -> amount * 3f
            is CardEffectDomain.SweepAway -> if ((easiest?.life ?: 0) < amount) 30f else -9f
            is CardEffectDomain.Repeat -> if (fight.steam > 1) 12f else 0f
            is CardEffectDomain.SwapHand -> if (fight.cards.size < 2) 1f else 0f
            is CardEffectDomain.LoseLife, is CardEffectDomain.BinFluff -> 0f
        }
    }

    private fun coming(fight: StairsFight): Int = fight.standing.sumOf { foe ->
        when (val plan = fight.plan(foe)) {
            is FoeMoveDomain.Hit -> plan.damage * plan.times
            else -> 0
        }
    }

    private fun bestLane(now: ClimbDomain): Int {
        if (now.atBoss) return 1
        return (0..2).filter { now.canOpen(row = now.row, lane = it) }
            .maxBy { lane -> liking(door = now.rooms[now.row][lane], now = now) }
    }

    private fun liking(door: DoorDomain, now: ClimbDomain): Int = when (door) {
        DoorDomain.TEA -> if (now.life < now.mostLife * 0.6f) 9 else 3
        DoorDomain.COFFIN -> 8
        DoorDomain.BREATHING -> if (now.life > 50) 7 else 1
        DoorDomain.WORKBENCH -> 6
        DoorDomain.AJAR -> 5
        DoorDomain.SWAP_TABLE -> if (now.buttons > 90) 6 else 3
        DoorDomain.PLAIN, DoorDomain.BOSS -> if (now.life > 30) 4 else 2
    }

    private fun sharpen(now: ClimbDomain) {
        val best = now.deck.indices.filter { now.deck[it].canSharpen }
            .maxByOrNull { liking(now.deck[it].card) }
        if (best == null) climb.onRoomLeft() else climb.onSharpened(best)
    }

    private fun worst(now: ClimbDomain): Int =
        now.deck.indices.minBy { index ->
            if (now.deck[index].card == CardDomain.FLUFF) 0 else liking(now.deck[index].card)
        }

    private fun wants(ware: WareDomain) = when (ware) {
        is WareDomain.Card -> liking(ware.card) > 6
        is WareDomain.Keepsake -> true
        is WareDomain.LoseCard -> false
    }

    private fun liking(card: CardDomain) = Liked[card] ?: 3

    private companion object {
        const val MOST_PAGES = 4_000
        const val MOST_STEPS = 4_000
    }
}
