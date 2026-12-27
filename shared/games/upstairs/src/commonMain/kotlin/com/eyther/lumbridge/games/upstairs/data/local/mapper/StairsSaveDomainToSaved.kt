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
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain

internal fun StairsSaveDomain.toSaved(): SavedStairs = SavedStairs(
    hero = record.hero.name,
    unlocked = record.unlocked.map { it.name },
    highestStair = record.best,
    bestHand = record.bestHand.toString(),
    goals = record.goals.mapKeys { it.key.name },
    secrets = record.secrets.map { it.name },
    hints = record.hints.map { it.name },
    todaysDate = record.daily?.day?.toString(),
    todaysStairs = record.daily?.stairs ?: 0,
    trouble = record.trouble.name,
    tops = record.tops.entries.associate { (hero, trouble) -> hero.name to trouble.name },
    bySuit = record.bySuit,
    quick = record.quick,
    climbNow = climb?.toSaved(),
)

private fun ClimbDomain.toSaved() = SavedClimb(
    hero = hero.name,
    seed = seed,
    luck = luck,
    deck = deck.map { it.toSaved() },
    firstDeck = firstDeck,
    stair = stair,
    climbed = climbed,
    score = score.toString(),
    hands = hands,
    swaps = swaps,
    hand = hand,
    pile = pile,
    charms = charms.map { it.toSaved() },
    treats = treats.map { it.name },
    buttons = buttons,
    levels = levels.mapKeys { it.key.name },
    played = played.mapKeys { it.key.name },
    playedHere = playedHere.map { it.name },
    napping = napping.map { it.name },
    ignored = ignored?.name,
    locked = locked.map { it.name },
    swappedAway = swappedAway,
    sneaks = sneaks,
    trouble = trouble.name,
    alterations = alterations.map { it.name },
    onSale = onSale.map { it.name },
    waiting = waiting.map { it.name },
    cardsLost = cardsLost,
    cardsMore = cardsMore,
    rulesPassed = rulesPassed,
    hasComplained = hasComplained,
    lastTreat = lastTreat?.name,
    bestHand = bestHand.toString(),
    endless = endless,
    day = day?.toString(),
    pay = when (val page = page) {
        is StairsPageDomain.Paid -> page.pay.toSaved()
        else -> null
    },
    shop = shop?.toSaved(),
    parcel = page.parcel?.toSaved(),
    choosing = page is StairsPageDomain.Choosing,
    top = page is StairsPageDomain.TopOfTheStairs,
)

private fun CardDomain.toSaved() = SavedCard(
    id = id,
    rank = rank.name,
    suit = suit.name,
    trim = trim?.name,
    finish = finish?.name,
    wax = wax?.name,
    learned = learned,
)

private fun OwnedCharmDomain.toSaved() = SavedCharm(
    charm = charm.name,
    grown = grown,
    finish = finish?.name,
    stickers = stickers.map { it.name },
    stairsLeft = stairsLeft,
)

private fun CharmOfferDomain.toSaved() = SavedOffer(
    charm = charm.name,
    finish = finish?.name,
    stickers = stickers.map { it.name },
)

private fun PayDomain.toSaved() = SavedPay(
    stair = stair,
    hands = hands,
    interest = interest,
    charms = charms,
    found = found,
    rent = rent,
    practised = practised,
)

private val StairsPageDomain.parcel: StairsPageDomain.Parcel?
    get() = when (this) {
        is StairsPageDomain.Parcel -> this
        else -> null
    }

private fun StairsPageDomain.Parcel.toSaved(): SavedOpenParcel = SavedOpenParcel(
    parcel = parcel.toSaved(),
    items = items.map { it.toSaved() },
    left = left,
    shop = when (val back = back) {
        is StairsPageDomain.Shop -> back.shop.toSaved()
        else -> null
    },
    below = back.parcel?.toSaved(),
)

private fun ParcelDomain.toSaved() = SavedParcel(kind = kind.name, size = size.name)

private fun ParcelItemDomain.toSaved(): SavedParcelItem = when (this) {
    is ParcelItemDomain.Card -> SavedParcelItem(card = card.toSaved())
    is ParcelItemDomain.Charm -> SavedParcelItem(charm = offer.toSaved())
    is ParcelItemDomain.Lesson -> SavedParcelItem(lesson = kind.name)
    is ParcelItemDomain.Treat -> SavedParcelItem(treat = treat.name)
}

private fun ShopDomain.toSaved() = SavedShop(
    offers = charms.map { it.toSaved() },
    treats = treats.map { it.name },
    lessons = lessons.map { it.name },
    parcels = parcels.map { it.toSaved() },
    looks = looks,
    freeLooks = freeLooks,
    isFree = isFree,
)
