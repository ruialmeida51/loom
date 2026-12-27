package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.rules

val CharmDomain.price: Int get() = StairsTuning.price(rules.rarity)

// What it would cost without any sale.
private val CharmOfferDomain.price: Int
    get() = when {
        StickerDomain.RENTED in stickers -> StairsTuning.RENTED_PRICE
        finish == null -> charm.price
        else -> charm.price + StairsTuning.price(finish)
    }

fun ClimbDomain.price(offer: CharmOfferDomain): Int = tablePrice(offer.price)

val ClimbDomain.treatPrice: Int get() = tablePrice(StairsTuning.TREAT_PRICE)

val ClimbDomain.lessonPrice: Int
    get() = if (bends(BendDomain.FREE_LESSONS)) 0 else tablePrice(StairsTuning.LESSON_PRICE)

fun ClimbDomain.price(parcel: ParcelDomain): Int {
    val isLesson = parcel.kind == ParcelKindDomain.LESSONS
    return if (isLesson && bends(BendDomain.FREE_LESSONS)) {
        0
    } else {
        tablePrice(StairsTuning.price(parcel))
    }
}

// What a charm brings in when it is sold.
val OwnedCharmDomain.worth: Int
    get() {
        val effect = charm.rules.effect
        val more = if (effect is CharmEffectDomain.WorthMore) effect.each * grown else 0
        val whole = CharmOfferDomain(charm = charm, finish = finish, stickers = stickers).price
        return (whole / 2).coerceAtLeast(1) + more
    }

// The shop that is open now, if one is.
val ClimbDomain.shop: ShopDomain?
    get() = when (val page = page) {
        is StairsPageDomain.Shop -> page.shop
        else -> null
    }

// What turning the table over costs now.
val ClimbDomain.lookPrice: Int
    get() {
        val free = (shop?.freeLooks ?: 0) + amount(BendDomain.FREE_LOOKS)
        val paid = (shop?.looks ?: 0) - free
        val off = count(AlterationDomain.REVOLVING_DOOR, AlterationDomain.MOTOR)
        val first = StairsTuning.LOOK_PRICE - off * StairsTuning.LOOK_PRICE_OFF
        return if (paid < 0) 0 else first + paid
    }

fun ClimbDomain.canPay(price: Int): Boolean =
    price == 0 || buttons - price >= -amount(BendDomain.MAY_OWE)

fun ClimbDomain.canBuy(offer: CharmOfferDomain): Boolean = canTake(offer) && canPay(price(offer))

fun ClimbDomain.canBuy(treat: TreatDomain): Boolean =
    treat in shop?.treats.orEmpty() && treats.size < treatPlaces && canPay(treatPrice)

/** Puts the pay in the purse and goes on to the shop, or to the top of the stairs. */
internal fun ClimbDomain.collected(pay: Int): ClimbDomain {
    val paid = copy(buttons = buttons + pay)
    val top = stair == StairsTuning.STAIRS && !endless
    return if (top) paid.copy(page = StairsPageDomain.TopOfTheStairs) else paid.atShop()
}

/** Opens the shop after a stair, with everything on it that was promised on the way. */
internal fun ClimbDomain.atShop(): ClimbDomain {
    val more = waiting.count { it == ShortcutDomain.MORE_ALTERATIONS }
    val stock = stock(looks = 0)
    val finished = waiting.count { it == ShortcutDomain.FINISHED_CHARM }
    val shop = stock.copy(
        charms = stock.charms.mapIndexed { index, offer ->
            if (index < finished) offer.copy(finish = finishOf(offer)) else offer
        },
        freeLooks = waiting.count { it == ShortcutDomain.FREE_LOOK },
        isFree = ShortcutDomain.FREE_TABLE in waiting,
    )
    return copy(
        waiting = waiting.filterNot { it in ForTheTable },
        page = StairsPageDomain.Shop(shop),
    ).withAlterationsOnSale(more)
}

private val ForTheTable = setOf(
    ShortcutDomain.MORE_ALTERATIONS,
    ShortcutDomain.FINISHED_CHARM,
    ShortcutDomain.FREE_LOOK,
    ShortcutDomain.FREE_TABLE,
)

private fun ClimbDomain.finishOf(offer: CharmOfferDomain): FinishDomain = offer.finish
    ?: dice(seed = seed, chance = Chance.SHOP, stair = stair, turn = -1).pick(FinishDomain.entries)

internal fun ClimbDomain.lookedAgain(): ClimbDomain {
    val open = shop ?: return this
    val looks = open.looks + 1
    val stock = stock(looks)
    val events = listOf(GrowthEventDomain.LOOK)
    return copy(
        buttons = buttons - lookPrice,
        charms = charms.grownBy(events),
        // The parcels stay where they are.
        page = StairsPageDomain.Shop(
            stock.copy(parcels = open.parcels, freeLooks = open.freeLooks),
        ),
    )
}

internal fun ClimbDomain.bought(offer: CharmOfferDomain): ClimbDomain =
    copy(buttons = buttons - price(offer))
        .withCharm(offer)
        .withShop { it.copy(charms = it.charms - offer) }

internal fun ClimbDomain.bought(treat: TreatDomain): ClimbDomain = copy(
    buttons = buttons - treatPrice,
    treats = treats + treat,
).withShop { it.copy(treats = it.treats - treat) }

internal fun ClimbDomain.practised(kind: HandKindDomain): ClimbDomain =
    copy(buttons = buttons - lessonPrice)
        .better(kind = kind, levels = 1)
        .withShop { it.copy(lessons = it.lessons - kind) }

internal fun ClimbDomain.sold(charm: CharmDomain): ClimbDomain {
    val owned = charms.first { it.charm == charm }
    return copy(
        buttons = buttons + owned.worth,
        charms = (charms - owned).grownBy(listOf(GrowthEventDomain.CHARM_SOLD)),
        napping = napping - charm,
    )
}

/** Moves [charm] by [places], which is below 0 to the left. */
internal fun ClimbDomain.moved(charm: CharmDomain, places: Int): ClimbDomain {
    val from = charms.indexOfFirst { it.charm == charm }
    val others = charms.toMutableList()
    val owned = others.removeAt(from)
    others.add((from + places).coerceIn(0, others.size), owned)
    return copy(charms = others)
}

// Leaves the shop for the next stair.
internal fun ClimbDomain.wentUp(): ClimbDomain =
    copy(stair = stair + 1, page = StairsPageDomain.Choosing)

internal fun ClimbDomain.withShop(change: (shop: ShopDomain) -> ShopDomain): ClimbDomain {
    val open = shop ?: return this
    return copy(page = StairsPageDomain.Shop(change(open)))
}

private fun ClimbDomain.tablePrice(price: Int): Int =
    if (shop?.isFree == true) 0 else reduced(price)

private fun ClimbDomain.stock(looks: Int): ShopDomain {
    val dice = dice(seed = seed, chance = Chance.SHOP, stair = stair, turn = looks)
    val table = count(AlterationDomain.LONGER_TABLE, AlterationDomain.LONGEST_TABLE)
    return ShopDomain(
        charms = anyOffers(dice = dice, count = StairsTuning.CHARMS_FOR_SALE + table),
        treats = dice.shuffle(OrdinaryTreats).take(StairsTuning.TREATS_FOR_SALE),
        lessons = dice.shuffle(HandKindDomain.entries)
            .filter(::canPractise)
            .take(StairsTuning.LESSONS_FOR_SALE),
        parcels = anyParcels(),
        looks = looks,
    )
}
