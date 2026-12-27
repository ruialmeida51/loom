package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.domain.rules

/** What a beaten stair changes, up to the pay that is waiting. */
internal fun ClimbDomain.beaten(): ClimbDomain {
    val awake = copy(napping = emptyList())
    val big = here.isBig
    val blue = hand.count { card(it).wax == WaxDomain.BLUE }
    val pay = awake.pay(practised = blue)
    val events = buildList {
        add(GrowthEventDomain.STAIR)
        if (big) add(GrowthEventDomain.BIG_STAIR)
    }
    val after = awake.copy(
        climbed = climbed + 1,
        charms = charms.grownBy(events).shrunkBy(events).map(OwnedCharmDomain::faded),
        hand = emptyList(),
        cardsMore = 0,
        rulesPassed = if (big) 0 else rulesPassed,
        hasComplained = hasComplained && !big,
        waiting = if (big) waiting - setOf(ShortcutDomain.BIG_PAY) else waiting,
        page = StairsPageDomain.Paid(pay),
    ).better(kind = playedHere.last(), levels = blue).withoutBroken()
    // There is new building work to be had on every floor.
    return if (big) after.copy(onSale = emptyList()).withAlterationsOnSale() else after
}

private fun OwnedCharmDomain.faded(): OwnedCharmDomain =
    copy(stairsLeft = (stairsLeft - 1).coerceAtLeast(0))

// Some charms do not last for ever, and nobody can say for how long they do.
private fun ClimbDomain.withoutBroken(): ClimbDomain {
    val dice = Dice(luck)
    val left = charms.filterNot { owned ->
        val breaks = owned.charm.rules.breaks
        breaks > 0 && !owned.isStuck && dice.below(breaks) == 0
    }
    return copy(charms = left, luck = dice.seed)
}

private fun ClimbDomain.pay(practised: Int): PayDomain {
    val charmPay = working().sumOf { charm ->
        val effect = charm.effect
        if (effect is CharmEffectDomain.AfterStair) {
            effect.buttons * when (effect.per) {
                PerDomain.GROWN -> charm.grown
                PerDomain.SWAP_LEFT -> swaps
                else -> 1
            }
        } else {
            0
        }
    }
    val found = if (here.isBig) waiting.count { it == ShortcutDomain.BIG_PAY } else 0
    return PayDomain(
        stair = here.pay,
        hands = hands * StairsTuning.BUTTONS_PER_HAND,
        interest = (buttons / StairsTuning.INTEREST_PER).coerceIn(0, mostInterest),
        charms = charmPay,
        found = found * StairsTuning.SHORTCUT_BIG_PAY,
        rent = charms.count { it.isRented } * StairsTuning.RENT,
        practised = practised,
    )
}

/** Practises [kind] by this many [levels]. */
internal fun ClimbDomain.better(kind: HandKindDomain, levels: Int): ClimbDomain =
    if (levels == 0) {
        this
    } else {
        copy(
            levels = this.levels + (kind to level(kind) + levels),
            charms = charms.grownBy(listOf(GrowthEventDomain.PRACTICE)),
        )
    }
