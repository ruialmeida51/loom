package com.eyther.lumbridge.games.upstairs.data.local.mapper

import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCard
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCharm
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedClimb
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedPay
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedShop
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.climb.shop
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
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
    charms = charms.map { SavedCharm(charm = it.charm.name, grown = it.grown) },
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
    bestHand = bestHand.toString(),
    endless = endless,
    day = day?.toString(),
    pay = when (val page = page) {
        is StairsPageDomain.Paid -> page.pay.toSaved()
        else -> null
    },
    shop = shop?.toSaved(),
    top = page is StairsPageDomain.TopOfTheStairs,
)

private fun CardDomain.toSaved() = SavedCard(
    id = id,
    rank = rank.name,
    suit = suit.name,
    trim = trim?.name,
    learned = learned,
)

private fun PayDomain.toSaved() =
    SavedPay(stair = stair, hands = hands, interest = interest, charms = charms)

private fun ShopDomain.toSaved() = SavedShop(
    charms = charms.map { it.name },
    treats = treats.map { it.name },
    lessons = lessons.map { it.name },
    looks = looks,
)
