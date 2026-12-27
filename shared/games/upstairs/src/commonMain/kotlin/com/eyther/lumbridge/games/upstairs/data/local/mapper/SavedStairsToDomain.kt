package com.eyther.lumbridge.games.upstairs.data.local.mapper

import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCard
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCharm
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedClimb
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedOffer
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedOpenParcel
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedParcel
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedParcelItem
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedPay
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedShop
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import kotlinx.datetime.LocalDate

internal fun SavedStairs.toDomain(): StairsSaveDomain = StairsSaveDomain(
    record = StairsRecordDomain(
        hero = named<HeroDomain>(hero) ?: HeroDomain.MOSS,
        unlocked = allNamed<UnlockDomain>(unlocked).toSet(),
        best = highestStair,
        bestHand = number(bestHand),
        goals = goals.byName<GoalDomain>(),
        secrets = allNamed<HandKindDomain>(secrets).toSet(),
        hints = allNamed<StairsHintDomain>(hints).toSet(),
        daily = todaysDate?.let { day ->
            DailyClimbDomain(day = LocalDate.parse(day), stairs = todaysStairs)
        },
        trouble = named<TroubleDomain>(trouble) ?: TroubleDomain.NONE,
        tops = beaten(),
        bySuit = bySuit,
        quick = quick,
    ),
    climb = climbNow?.toDomain(),
)

// The first version only counted wins, so they go to whoever is chosen now.
private fun SavedStairs.beaten(): Map<HeroDomain, TroubleDomain> {
    val chosen = named<HeroDomain>(hero)
    val wins = goals.byName<GoalDomain>()[GoalDomain.CLIMBS_WON] ?: 0
    if (tops.isEmpty() && wins > 0 && chosen != null) return mapOf(chosen to TroubleDomain.NONE)
    return tops.entries.mapNotNull { (hero, trouble) ->
        val climber = named<HeroDomain>(hero)
        val most = named<TroubleDomain>(trouble)
        if (climber == null || most == null) null else climber to most
    }.toMap()
}

// A climb this version cannot make whole is left out. Its records are kept.
private fun SavedClimb.toDomain(): ClimbDomain? {
    val hero = named<HeroDomain>(hero) ?: return null
    val cards = deck.mapNotNull { it.toDomain() }
    val ids = cards.map { it.id }.toSet()
    val whole = cards.size == deck.size && ids.size == cards.size && stair > 0
    if (!whole || !ids.containsAll(hand + pile)) return null
    return ClimbDomain(
        hero = hero,
        seed = seed,
        luck = luck,
        deck = cards,
        firstDeck = firstDeck,
        stair = stair,
        climbed = climbed,
        score = number(score),
        hands = hands,
        swaps = swaps,
        hand = hand,
        pile = pile,
        charms = charms.mapNotNull { it.toDomain() },
        treats = allNamed<TreatDomain>(treats),
        buttons = buttons,
        levels = levels.byName<HandKindDomain>(),
        played = played.byName<HandKindDomain>(),
        playedHere = allNamed<HandKindDomain>(playedHere),
        napping = allNamed<CharmDomain>(napping),
        ignored = named<SuitDomain>(ignored),
        locked = allNamed<CharmDomain>(locked).toSet(),
        swappedAway = swappedAway,
        sneaks = sneaks,
        trouble = named<TroubleDomain>(trouble) ?: TroubleDomain.NONE,
        alterations = allNamed<AlterationDomain>(alterations).toSet(),
        onSale = allNamed<AlterationDomain>(onSale),
        waiting = allNamed<ShortcutDomain>(waiting),
        cardsLost = cardsLost,
        cardsMore = cardsMore,
        rulesPassed = rulesPassed,
        hasComplained = hasComplained,
        lastTreat = named<TreatDomain>(lastTreat),
        bestHand = number(bestHand),
        endless = endless,
        day = day?.let(LocalDate::parse),
        page = page(),
    )
}

private fun SavedClimb.page(): StairsPageDomain = when {
    pay != null -> StairsPageDomain.Paid(pay.toDomain())
    shop != null -> StairsPageDomain.Shop(shop.toDomain())
    parcel != null -> parcel.toDomain()
    choosing -> StairsPageDomain.Choosing
    top -> StairsPageDomain.TopOfTheStairs
    else -> StairsPageDomain.Playing
}

private fun SavedCharm.toDomain(): OwnedCharmDomain? {
    val charm = named<CharmDomain>(charm) ?: return null
    return OwnedCharmDomain(
        charm = charm,
        grown = grown,
        finish = named<FinishDomain>(finish),
        stickers = allNamed<StickerDomain>(stickers).toSet(),
        stairsLeft = stairsLeft,
    )
}

private fun SavedOffer.toDomain(): CharmOfferDomain? {
    val charm = named<CharmDomain>(charm) ?: return null
    return CharmOfferDomain(
        charm = charm,
        finish = named<FinishDomain>(finish),
        stickers = allNamed<StickerDomain>(stickers).toSet(),
    )
}

private fun SavedPay.toDomain() = PayDomain(
    stair = stair,
    hands = hands,
    interest = interest,
    charms = charms,
    found = found,
    rent = rent,
    practised = practised,
)

// One that is not known any more is as good as gone.
private fun SavedOpenParcel.toDomain(): StairsPageDomain {
    val back = when {
        below != null -> below.toDomain()
        shop != null -> StairsPageDomain.Shop(shop.toDomain())
        else -> StairsPageDomain.Choosing
    }
    val parcel = parcel.toDomain() ?: return back
    return StairsPageDomain.Parcel(
        parcel = parcel,
        items = items.mapNotNull { it.toDomain() },
        left = left,
        back = back,
    )
}

private fun SavedParcel.toDomain(): ParcelDomain? {
    val kind = named<ParcelKindDomain>(kind) ?: return null
    val size = named<ParcelSizeDomain>(size) ?: return null
    return ParcelDomain(kind = kind, size = size)
}

private fun SavedParcelItem.toDomain(): ParcelItemDomain? = when {
    card != null -> card.toDomain()?.let(ParcelItemDomain::Card)
    charm != null -> charm.toDomain()?.let(ParcelItemDomain::Charm)
    lesson != null -> named<HandKindDomain>(lesson)?.let(ParcelItemDomain::Lesson)
    else -> named<TreatDomain>(treat)?.let(ParcelItemDomain::Treat)
}

private fun SavedShop.toDomain() = ShopDomain(
    charms = allNamed<CharmDomain>(charms).map { CharmOfferDomain(it) } +
        offers.mapNotNull { it.toDomain() },
    treats = allNamed<TreatDomain>(treats),
    lessons = allNamed<HandKindDomain>(lessons),
    parcels = parcels.mapNotNull { it.toDomain() },
    looks = looks,
    freeLooks = freeLooks,
    isFree = isFree,
)

private fun SavedCard.toDomain(): CardDomain? {
    val rank = named<RankDomain>(rank) ?: return null
    val suit = named<SuitDomain>(suit) ?: return null
    return CardDomain(
        id = id,
        rank = rank,
        suit = suit,
        trim = named<TrimDomain>(trim),
        finish = named<FinishDomain>(finish),
        wax = named<WaxDomain>(wax),
        learned = learned,
    )
}

private fun number(text: String): WholeNumber = WholeNumber.read(text) ?: WholeNumber.Zero

private inline fun <reified T : Enum<T>> named(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }

private inline fun <reified T : Enum<T>> allNamed(names: List<String>): List<T> =
    names.mapNotNull { named<T>(it) }

// Whatever this version does not know is left out.
private inline fun <reified T : Enum<T>> Map<String, Int>.byName(): Map<T, Int> =
    entries.mapNotNull { (name, amount) -> named<T>(name)?.let { it to amount } }.toMap()
