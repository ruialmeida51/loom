package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain

/** The parcels on the table of this stair. */
internal fun ClimbDomain.anyParcels(): List<ParcelDomain> {
    val dice = dice(seed = seed, chance = Chance.PARCELS, stair = stair)
    // Whoever is one of them hears from the others more often.
    val more = if (hero == HeroDomain.GHOST) StairsTuning.GHOSTS_FOR_GHOSTS else 1
    return List(StairsTuning.PARCELS_FOR_SALE) {
        ParcelDomain(
            kind = dice.weighed(ParcelKindDomain.entries) { kind ->
                StairsTuning.weight(kind) * if (kind == ParcelKindDomain.GHOSTS) more else 1
            },
            size = dice.weighed(ParcelSizeDomain.entries, weight = StairsTuning::weight),
        )
    }
}

private fun <T> Dice.weighed(among: List<T>, weight: (each: T) -> Int): T = among
    .firstWithin(roll = roll() * among.sumOf(weight)) { weight(it).toFloat() } ?: among.last()

/** The one that [roll] lands on, when each is as long as its weight. Null when it is past all. */
internal fun <T> List<T>.firstWithin(roll: Float, weight: (each: T) -> Float): T? {
    var left = roll
    return firstOrNull { each ->
        left -= weight(each)
        left < 0
    }
}

fun ClimbDomain.canBuy(parcel: ParcelDomain): Boolean =
    parcel in shop?.parcels.orEmpty() && canPay(price(parcel))

internal fun ClimbDomain.bought(parcel: ParcelDomain): ClimbDomain =
    copy(buttons = buttons - price(parcel))
        .withShop { it.copy(parcels = it.parcels - parcel) }
        .opened(parcel)

/** Opens [parcel], and goes back to the page that is open now once it is done with. */
internal fun ClimbDomain.opened(parcel: ParcelDomain): ClimbDomain {
    val dice = Dice(luck)
    val items = inside(parcel = parcel, dice = dice)
    return copy(
        luck = dice.seed,
        page = StairsPageDomain.Parcel(
            parcel = parcel,
            items = items,
            left = parcel.size.kept,
            back = page,
        ),
    ).readyForParcel()
}

private fun ClimbDomain.inside(parcel: ParcelDomain, dice: Dice): List<ParcelItemDomain> {
    val count = parcel.inside
    return when (parcel.kind) {
        ParcelKindDomain.CARDS -> List(count) { ParcelItemDomain.Card(dice.anyCard()) }
        ParcelKindDomain.TREATS -> {
            val ghosts = if (has(AlterationDomain.CHIMNEY_LETTERBOX)) {
                StairsTuning.GHOSTS_IN_TREATS
            } else {
                0f
            }
            val notes = List(count) { dice.roll() }.count { it < ghosts }
            val treats = dice.ghostNotes(notes) + dice.shuffle(OrdinaryTreats)
            treats.take(count).map(ParcelItemDomain::Treat)
        }
        ParcelKindDomain.LESSONS -> dice.shuffle(HandKindDomain.entries)
            .filter(::canPractise)
            .take(count)
            .map(ParcelItemDomain::Lesson)
        ParcelKindDomain.CHARMS ->
            anyOffers(dice = dice, count = count).map(ParcelItemDomain::Charm)
        ParcelKindDomain.GHOSTS -> dice.ghostNotes(count).map(ParcelItemDomain::Treat)
    }
}

// The two best notes hardly ever come.
private fun Dice.ghostNotes(count: Int): List<TreatDomain> {
    val rare = OddNotes.filter { roll() < StairsTuning.ODD_THINGS_IN_PARCELS * count }
    return (rare + shuffle(GhostNotes - OddNotes.toSet())).take(count)
}

private val OddNotes = listOf(TreatDomain.PENTHOUSE_KEY, TreatDomain.LONG_NIGHT)

/** Any card, now and then with something done to it. */
internal fun Dice.anyCard(ranks: List<RankDomain> = RankDomain.entries): CardDomain {
    val card = CardDomain(id = 0, rank = pick(ranks), suit = pick(SuitDomain.entries))
    val trimmed = roll() < StairsTuning.TRIMMED_IN_PARCELS
    val waxed = roll() < StairsTuning.WAXED_IN_PARCELS
    return card.copy(
        trim = if (trimmed) pick(TrimDomain.entries) else null,
        wax = if (waxed) pick(WaxDomain.entries) else null,
    )
}

/** Whether [item] of the open parcel can be kept now, with this many cards [picked]. */
fun ClimbDomain.canKeep(item: ParcelItemDomain, picked: Int): Boolean = when (item) {
    is ParcelItemDomain.Card, is ParcelItemDomain.Lesson -> true
    is ParcelItemDomain.Charm -> canTake(item.offer)
    is ParcelItemDomain.Treat -> {
        // Out of a pocket these make their own room. Out of a parcel they do not.
        val needsRoom = item.treat.effect is TreatEffectDomain.RepeatsLast ||
            item.treat.effect is TreatEffectDomain.GivesTreats
        (!needsRoom || treats.size < treatPlaces) && canUse(treat = item.treat, picked = picked)
    }
}

/** Keeps [item] of the open [parcel]. A treat is used at once, on the cards [picked]. */
internal fun ClimbDomain.kept(
    item: ParcelItemDomain,
    parcel: StairsPageDomain.Parcel,
    picked: List<Int>,
): ClimbDomain {
    val open = parcel.copy(items = parcel.items - item, left = parcel.left - 1)
    val after = when (item) {
        is ParcelItemDomain.Card -> withCards(cards = listOf(item.card), areHeld = false)
        is ParcelItemDomain.Charm -> withCharm(item.offer)
        is ParcelItemDomain.Lesson -> better(kind = item.kind, levels = 1)
        is ParcelItemDomain.Treat -> did(treat = item.treat, picked = picked)
    }.copy(page = open)
    return if (open.left == 0 || open.items.isEmpty()) after.closed(open) else after
}

/** Leaves the rest of [parcel] where it is. */
internal fun ClimbDomain.left(parcel: StairsPageDomain.Parcel): ClimbDomain =
    copy(charms = charms.grownBy(listOf(GrowthEventDomain.PARCEL_LEFT))).closed(parcel)

private fun ClimbDomain.closed(parcel: StairsPageDomain.Parcel): ClimbDomain =
    copy(hand = emptyList(), pile = emptyList(), page = parcel.back).readyForParcel()

// There may be another one below it that waits for its cards.
private fun ClimbDomain.readyForParcel(): ClimbDomain = when (val page = page) {
    is StairsPageDomain.Parcel -> if (page.parcel.kind.needsHand) dealtForParcel() else this
    else -> this
}
