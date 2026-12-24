package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain
import com.eyther.lumbridge.games.upstairs.domain.rules

private const val BUTTONS_AT_ONCE = 5
private const val SWAPPED_AT_ONCE = 20

/** What [charm] does right now, which for a mirror is what the one after it does. */
internal data class WorkingCharm(
    val charm: CharmDomain,
    val effect: CharmEffectDomain,
    val grown: Int,
)

/** Every charm that does something, from left to right. Those asleep do nothing. */
internal fun ClimbDomain.working(): List<WorkingCharm> = charms.mapIndexedNotNull { place, owned ->
    val shown = charms.drop(place)
        .firstOrNull { it.charm.rules.effect !is CharmEffectDomain.CopiesNext }
    if (shown == null || owned.charm in napping || shown.charm in napping) {
        null
    } else {
        WorkingCharm(
            charm = owned.charm,
            effect = shown.charm.rules.effect,
            grown = shown.grown,
        )
    }
}

/** How much charms change of the rule [bend]. 0 when none does. */
internal fun ClimbDomain.amount(bend: BendDomain): Int = working().sumOf { working ->
    val effect = working.effect
    if (effect is CharmEffectDomain.Bends && effect.bend == bend) effect.amount else 0
}

internal fun ClimbDomain.bends(bend: BendDomain): Boolean = amount(bend) > 0

/** Every rule that charms change now. */
internal fun ClimbDomain.bends(): Set<BendDomain> = buildSet {
    for (working in working()) {
        when (val effect = working.effect) {
            is CharmEffectDomain.Bends -> add(effect.bend)
            else -> Unit
        }
    }
}

/** How many of [per] there are now, for a charm that is [grown] this far. */
internal fun ClimbDomain.howMany(per: PerDomain, grown: Int): Int = when (per) {
    PerDomain.HAND -> 1
    PerDomain.GROWN -> grown
    PerDomain.SWAP_LEFT -> swaps
    PerDomain.CARD_IN_PILE -> pile.size
    PerDomain.CHARM -> charms.size
    PerDomain.FIVE_BUTTONS -> buttons.coerceAtLeast(0) / BUTTONS_AT_ONCE
    PerDomain.CARD_GONE -> (firstDeck - deck.size).coerceAtLeast(0)
    PerDomain.TRIMMED_CARD -> deck.count { it.trim != null }
    PerDomain.SNEAK -> sneaks
    PerDomain.TWENTY_SWAPPED -> swappedAway / SWAPPED_AT_ONCE
}

/** What a charm that is worth more or less over time comes to now. Null for any other. */
fun ClimbDomain.worthNow(owned: OwnedCharmDomain): GainDomain? =
    when (val effect = owned.charm.rules.effect) {
        is CharmEffectDomain.WholeHand -> if (effect.per == PerDomain.HAND) {
            null
        } else {
            effect.gain.many(howMany(per = effect.per, grown = owned.grown))
        }
        is CharmEffectDomain.AfterStair -> if (effect.per == PerDomain.GROWN) {
            GainDomain(buttons = effect.buttons * owned.grown)
        } else {
            null
        }
        else -> null
    }
