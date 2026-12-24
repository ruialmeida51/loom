package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GrowthEventDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.rules

val CharmDomain.price: Int get() = StairsTuning.price(rules.rarity)

// What a charm brings in when it is sold.
val OwnedCharmDomain.worth: Int
    get() {
        val effect = charm.rules.effect
        val more = if (effect is CharmEffectDomain.WorthMore) effect.each * grown else 0
        return charm.price / 2 + more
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
        val paid = (shop?.looks ?: 0) - amount(BendDomain.FREE_LOOKS)
        return if (paid < 0) 0 else StairsTuning.LOOK_PRICE + paid
    }

fun ClimbDomain.canPay(price: Int): Boolean =
    price == 0 || buttons - price >= -amount(BendDomain.MAY_OWE)

fun ClimbDomain.canBuy(charm: CharmDomain): Boolean =
    charms.size < places && canPay(charm.price)

fun ClimbDomain.canBuy(treat: TreatDomain): Boolean =
    treat in shop?.treats.orEmpty() && treats.size < StairsTuning.TREAT_PLACES &&
        canPay(StairsTuning.TREAT_PRICE)

/** Puts the pay in the purse and goes on to the shop, or to the top of the stairs. */
internal fun ClimbDomain.collected(pay: Int): ClimbDomain {
    val paid = copy(buttons = buttons + pay)
    val top = stair == StairsTuning.STAIRS && !endless
    return if (top) paid.copy(page = StairsPageDomain.TopOfTheStairs) else paid.opened()
}

/** Opens the shop after a stair. */
internal fun ClimbDomain.opened(): ClimbDomain =
    copy(page = StairsPageDomain.Shop(stock(looks = 0)))

internal fun ClimbDomain.lookedAgain(): ClimbDomain {
    val looks = (shop?.looks ?: 0) + 1
    return copy(
        buttons = buttons - lookPrice,
        page = StairsPageDomain.Shop(stock(looks)),
    )
}

internal fun ClimbDomain.bought(charm: CharmDomain): ClimbDomain =
    copy(buttons = buttons - charm.price)
        .withCharm(charm)
        .onTable { it.copy(charms = it.charms - charm) }

internal fun ClimbDomain.bought(treat: TreatDomain): ClimbDomain = copy(
    buttons = buttons - StairsTuning.TREAT_PRICE,
    treats = treats + treat,
).onTable { it.copy(treats = it.treats - treat) }

internal fun ClimbDomain.practised(kind: HandKindDomain): ClimbDomain =
    copy(buttons = buttons - StairsTuning.LESSON_PRICE)
        .better(kind = kind, levels = 1)
        .onTable { it.copy(lessons = it.lessons - kind) }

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

/** Whether there is a place for what lies on the way of [shortcut]. */
fun ClimbDomain.hasRoom(shortcut: ShortcutDomain): Boolean = when (shortcut) {
    ShortcutDomain.CHARM -> charms.size < places
    ShortcutDomain.TREATS -> treats.size < StairsTuning.TREAT_PLACES
    ShortcutDomain.BUTTONS, ShortcutDomain.PRACTICE -> true
}

/** Goes past the stair ahead without beating it, and picks up what lies there. */
internal fun ClimbDomain.sneakedPast(): ClimbDomain {
    val found = shortcut(ahead) ?: return this
    val past = copy(stair = stair + 1, climbed = climbed + 1, sneaks = sneaks + 1)
    val dice = Dice(luck)
    return when (found) {
        ShortcutDomain.BUTTONS -> past.copy(buttons = buttons + StairsTuning.SHORTCUT_BUTTONS)
        ShortcutDomain.CHARM -> past.withAnyCharm(dice)
        ShortcutDomain.PRACTICE ->
            past.better(kind = favourite, levels = StairsTuning.SHORTCUT_LEVELS)
        ShortcutDomain.TREATS -> {
            val room = StairsTuning.TREAT_PLACES - treats.size
            past.copy(treats = treats + dice.shuffle(TreatDomain.entries).take(room))
        }
    }.copy(luck = dice.seed)
}

internal fun ClimbDomain.wentUp(): ClimbDomain = copy(stair = stair + 1).startStair()

// The kind of hand that was played most, which is a pair before anything was.
val ClimbDomain.favourite: HandKindDomain
    get() = played.maxByOrNull { it.value }?.key ?: HandKindDomain.PAIR

internal fun ClimbDomain.withAnyCharm(dice: Dice): ClimbDomain {
    val charm = anyCharm(dice = dice, taken = emptySet())
    return if (charms.size >= places || charm == null) this else withCharm(charm)
}

// Whatever multiplies goes last by itself, because that is worth the most.
private fun ClimbDomain.withCharm(charm: CharmDomain): ClimbDomain {
    val owned = OwnedCharmDomain(charm = charm, grown = charm.rules.starts)
    val firstTimes = charms.indexOfFirst { it.charm.multiplies }
    val place = if (charm.multiplies || firstTimes < 0) charms.size else firstTimes
    return copy(charms = charms.take(place) + owned + charms.drop(place))
}

private val CharmDomain.multiplies: Boolean
    get() = when (val effect = rules.effect) {
        is CharmEffectDomain.WholeHand -> effect.gain.times != WHOLE
        else -> false
    }

private fun ClimbDomain.better(kind: HandKindDomain, levels: Int): ClimbDomain = copy(
    levels = this.levels + (kind to level(kind) + levels),
    charms = charms.grownBy(listOf(GrowthEventDomain.PRACTICE)),
)

private fun ClimbDomain.onTable(change: (shop: ShopDomain) -> ShopDomain): ClimbDomain {
    val open = shop ?: return this
    return copy(page = StairsPageDomain.Shop(change(open)))
}

private fun ClimbDomain.stock(looks: Int): ShopDomain {
    val dice = dice(seed = seed, chance = Chance.SHOP, stair = stair, turn = looks)
    val offered = mutableSetOf<CharmDomain>()
    repeat(StairsTuning.CHARMS_FOR_SALE) {
        anyCharm(dice = dice, taken = offered)?.let(offered::add)
    }
    return ShopDomain(
        charms = offered.toList(),
        treats = dice.shuffle(TreatDomain.entries).take(StairsTuning.TREATS_FOR_SALE),
        lessons = dice.shuffle(HandKindDomain.entries)
            .filter { !it.secret || it in played }
            .take(StairsTuning.LESSONS_FOR_SALE),
        looks = looks,
    )
}

/**
 * Any charm that was found before and is not here yet, the common ones more often. The dice put all
 * of them in line first, so that what somebody owns changes only its own place on the table.
 */
private fun ClimbDomain.anyCharm(dice: Dice, taken: Set<CharmDomain>): CharmDomain? {
    val roll = dice.roll()
    val line = dice.shuffle(CharmDomain.entries).filter { it !in locked }
    val free = line.filter { it !in taken && !has(it) }
    val rarities = line.map { it.rules.rarity }.distinct().sorted()
    var left = roll * rarities.sumOf(StairsTuning::weight)
    val rarity = rarities.firstOrNull { rarity ->
        left -= StairsTuning.weight(rarity)
        left < 0
    }
    return free.firstOrNull { it.rules.rarity == rarity } ?: free.firstOrNull()
}
