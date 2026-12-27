package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.rules

/**
 * Any charm that was found before and is not here yet, the common ones more often. The dice put all
 * of them in line first, so that what somebody owns changes only its own place on the table.
 *
 * @param rarity null when it can be any.
 */
internal fun ClimbDomain.anyCharm(
    dice: Dice,
    taken: Set<CharmDomain> = emptySet(),
    rarity: RarityDomain? = null,
): CharmDomain? {
    val roll = dice.roll()
    val line = dice.shuffle(CharmDomain.entries).filter { it !in locked }
    val free = line.filter { it !in taken && !has(it) }
    if (rarity != null) return free.firstOrNull { it.rules.rarity == rarity }
    val rarities = line.map { it.rules.rarity }.distinct().sorted()
    var left = roll * rarities.sumOf(StairsTuning::weight)
    val found = rarities.firstOrNull { each ->
        left -= StairsTuning.weight(each)
        left < 0
    }
    return free.firstOrNull { it.rules.rarity == found } ?: free.firstOrNull()
}

/** [count] different charms with whatever finish and stickers they happen to have. */
internal fun ClimbDomain.anyOffers(dice: Dice, count: Int): List<CharmOfferDomain> = buildList {
    repeat(count) {
        val taken = this.map { it.charm }.toSet()
        val charm = anyCharm(dice = dice, taken = taken)
        val finish = anyFinish(dice)
        val stickers = anyStickers(dice)
        if (charm != null) add(CharmOfferDomain(charm, finish = finish, stickers = stickers))
    }
}

/** Null most of the time. */
internal fun ClimbDomain.anyFinish(dice: Dice): FinishDomain? {
    val more = when {
        has(AlterationDomain.MORE_VARNISH) -> 4
        has(AlterationDomain.VARNISH) -> 2
        else -> 1
    }
    var left = dice.roll()
    return FinishDomain.entries.reversed().firstOrNull { finish ->
        left -= StairsTuning.chance(finish) * more
        left < 0
    }
}

private fun ClimbDomain.anyStickers(dice: Dice): Set<StickerDomain> = buildSet {
    val rolls = StickerDomain.entries.associateWith { dice.roll() < StairsTuning.STICKERS_ON }
    fun gets(sticker: StickerDomain, from: TroubleDomain) =
        trouble >= from && rolls.getValue(sticker)
    // Nobody is stuck with something that stops working.
    when {
        gets(StickerDomain.STUCK, from = TroubleDomain.STICKY) -> add(StickerDomain.STUCK)
        gets(StickerDomain.FADING, from = TroubleDomain.FADING) -> add(StickerDomain.FADING)
    }
    if (gets(StickerDomain.RENTED, from = TroubleDomain.RENT)) add(StickerDomain.RENTED)
}

internal fun ClimbDomain.withAnyCharm(dice: Dice, rarity: RarityDomain? = null): ClimbDomain {
    val charm = anyCharm(dice = dice, rarity = rarity)
    return if (charms.size >= places || charm == null) this else with(CharmOfferDomain(charm))
}

/** Whether there is a place for it. One that is see-through needs none. */
fun ClimbDomain.hasPlace(offer: CharmOfferDomain): Boolean =
    charms.size < places || offer.finish == FinishDomain.SEE_THROUGH

// Whatever multiplies goes last by itself, because that is worth the most.
internal fun ClimbDomain.with(offer: CharmOfferDomain): ClimbDomain {
    val owned = OwnedCharmDomain(
        charm = offer.charm,
        grown = offer.charm.rules.starts,
        finish = offer.finish,
        stickers = offer.stickers,
        stairsLeft = if (StickerDomain.FADING in offer.stickers) {
            StairsTuning.STAIRS_BEFORE_FADED
        } else {
            0
        },
    )
    val firstTimes = charms.indexOfFirst { it.charm.multiplies }
    val place = if (offer.charm.multiplies || firstTimes < 0) charms.size else firstTimes
    return copy(charms = charms.take(place) + owned + charms.drop(place))
}

private val CharmDomain.multiplies: Boolean
    get() = when (val effect = rules.effect) {
        is CharmEffectDomain.WholeHand -> effect.gain.times != WHOLE
        else -> false
    }
