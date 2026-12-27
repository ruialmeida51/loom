package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsBot.Skill
import com.eyther.lumbridge.games.upstairs.domain.climb.StairsClimb
import com.eyther.lumbridge.games.upstairs.domain.climb.alterationPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.bought
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.drawn
import com.eyther.lumbridge.games.upstairs.domain.climb.favourite
import com.eyther.lumbridge.games.upstairs.domain.climb.lookPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.practised
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.climb.sight
import com.eyther.lumbridge.games.upstairs.domain.climb.worth
import com.eyther.lumbridge.games.upstairs.domain.hands.readHand
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain

/** Buys between two stairs. */
internal class Shopper(
    private val stairs: StairsClimb,
    private val skill: Skill,
    private val dice: Dice,
) {
    private val climb: ClimbDomain get() = stairs.climb

    fun shop() = when (skill) {
        Skill.CARELESS -> buyAnything()
        Skill.SENSIBLE -> buySensibly()
        Skill.STRONG -> buyWell()
    }

    private fun buyAnything() {
        val shop = climb.shop ?: return
        for (charm in dice.shuffle(shop.charms)) stairs.onCharmBought(charm)
        for (treat in shop.treats) stairs.onTreatBought(treat)
        for (kind in shop.lessons) stairs.onPractised(kind)
        for (alteration in climb.onSale) stairs.onAlterationBought(alteration)
        buyParcel(kept = 0)
    }

    private fun buySensibly() {
        while (buyOneCharm()) Unit
        val lesson = climb.shop?.lessons.orEmpty().firstOrNull { it == climb.favourite }
        if (lesson != null) stairs.onPractised(lesson)
        climb.shop?.treats.orEmpty().forEach { if (climb.buttons >= RICH) stairs.onTreatBought(it) }
        // Whoever has plenty looks at another table.
        if (climb.buttons >= VERY_RICH) {
            stairs.onLookedAgain()
            while (buyOneCharm()) Unit
        }
        buyAlteration(kept = 5)
        buyParcel(kept = 15)
    }

    // Keeps enough for the interest, and turns the table over with the rest.
    private fun buyWell() {
        repeat(MOST_LOOKS) { turn ->
            if (turn > 0) stairs.onLookedAgain()
            while (buyOneCharm()) Unit
            buyLessons()
            val kept = (climb.stair * 2).coerceAtMost(MOST_KEPT)
            buyAlteration(kept = kept / 2)
            if (climb.buttons - climb.lookPrice < kept) {
                buyParcel(kept)
                return
            }
            climb.shop?.treats.orEmpty().forEach {
                if (climb.buttons >= kept) stairs.onTreatBought(it)
            }
        }
    }

    private fun buyAlteration(kept: Int) {
        for (alteration in climb.onSale) {
            if (climb.buttons - climb.alterationPrice >= kept) {
                stairs.onAlterationBought(alteration)
            }
        }
    }

    // One at the end, as it closes the table until it is unpacked.
    private fun buyParcel(kept: Int) {
        climb.shop?.parcels.orEmpty()
            .firstOrNull { climb.buttons - climb.price(it) >= kept }
            ?.let(stairs::onParcelBought)
    }

    private fun buyLessons() {
        for (kind in climb.shop?.lessons.orEmpty()) {
            val better = climb.practised(kind).value() / climb.value()
            if (better > WORTH_A_LESSON) stairs.onPractised(kind)
        }
    }

    // The charm that makes the most of a few hands, if it is worth its place.
    private fun buyOneCharm(): Boolean {
        val charms = climb.shop?.charms.orEmpty()
        val now = climb.value()
        val worst = if (climb.charms.size < climb.places) {
            null
        } else {
            climb.charms.filter { !it.isStuck }.map { it.charm }.maxByOrNull { climb.without(it).value() }
        }
        val room = if (worst == null) climb else climb.without(worst)
        val refund = worst?.let { gone -> climb.charms.first { it.charm == gone }.worth } ?: 0
        val best = charms.filter { climb.canPay(climb.price(it) - refund) }
            .maxByOrNull { room.with(it).value() } ?: return false
        val better = room.with(best).value()
        if (better < now * if (worst == null) 1.02 else BETTER) return false
        if (worst != null) stairs.onCharmSold(worst)
        stairs.onCharmBought(best)
        return climb.has(best.charm)
    }

    private fun ClimbDomain.with(offer: CharmOfferDomain) = bought(offer)

    private fun ClimbDomain.without(charm: CharmDomain) =
        copy(charms = charms.filterNot { it.charm == charm })

    /** What a few stairs of this climb come to, and a guess at what no hand shows. */
    private fun ClimbDomain.value(): Double {
        val dice = Dice(stair)
        val strong = skill == Skill.STRONG
        val hoped = charms.map { if (it.charm in Growing) it.copy(grown = it.grown + 4) else it }
        val shown = (0 until if (strong) 4 else 1).sumOf {
            var guess = copy(
                charms = hoped,
                pile = dice.shuffle(deck.map { it.id }),
                napping = emptyList(),
                playedHere = emptyList(),
            )
            (HANDS_A_STAIR downTo 1).sumOf { left ->
                guess = guess.copy(hand = emptyList(), hands = left, swaps = left - 1).drawn()
                val more = if (strong) guess.pile.take(SWAPPED) else emptyList()
                val (picked, worth) = guess.copy(hand = guess.hand + more).best()
                val kind = readHand(cards = picked.map(guess::card), sight = guess.sight).kind
                guess = guess.copy(playedHere = guess.playedHere + kind)
                worth
            }
        }
        return shown * (1 + charms.sumOf { quiet(it.charm) })
    }

    private fun ClimbDomain.quiet(charm: CharmDomain): Double =
        when (val effect = charm.rules.effect) {
            is CharmEffectDomain.AfterStair ->
                if (stair < EARLY && effect.per != PerDomain.SWAP_LEFT) 0.35 else 0.05
            is CharmEffectDomain.Bends -> 0.12
            is CharmEffectDomain.WorthMore -> 0.05
            is CharmEffectDomain.Teaches -> 0.3
            is CharmEffectDomain.BringsTreats, is CharmEffectDomain.MayPractise,
            is CharmEffectDomain.TrimsFaces -> 0.15
            else -> 0.0
        }

    private companion object {
        const val HANDS_A_STAIR = 3
        const val BETTER = 1.07
        const val MOST_LOOKS = 6
        const val MOST_KEPT = 25
        const val WORTH_A_LESSON = 1.025

        // Some swaps make a hand about as good as this many cards more.
        const val SWAPPED = 2
        const val RICH = 20
        const val VERY_RICH = 35
        const val EARLY = 9
        val Growing = CharmDomain.entries.filter { charm ->
            charm.rules.growth.any { growth ->
                val by = growth.by
                by != null && by > 0 && growth.on != GrowthEventDomain.CHARM_SOLD &&
                    growth.on != GrowthEventDomain.CARD_GONE
            }
        }.toSet()
    }
}
