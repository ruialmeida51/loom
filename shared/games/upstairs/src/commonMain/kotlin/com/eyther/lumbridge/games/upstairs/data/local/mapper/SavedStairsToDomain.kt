package com.eyther.lumbridge.games.upstairs.data.local.mapper

import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCard
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedClimb
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedPay
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedShop
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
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
        bySuit = bySuit,
        quick = quick,
    ),
    climb = climbNow?.toDomain(),
)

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
        charms = charms.mapNotNull { saved ->
            named<CharmDomain>(saved.charm)?.let { OwnedCharmDomain(it, saved.grown) }
        },
        treats = allNamed<TreatDomain>(treats),
        buttons = buttons,
        levels = levels.byName<HandKindDomain>(),
        played = played.byName<HandKindDomain>(),
        playedHere = allNamed<HandKindDomain>(playedHere),
        napping = allNamed<CharmDomain>(napping),
        ignored = named<HeroDomain>(ignored),
        locked = allNamed<CharmDomain>(locked).toSet(),
        swappedAway = swappedAway,
        sneaks = sneaks,
        bestHand = number(bestHand),
        endless = endless,
        day = day?.let(LocalDate::parse),
        page = page(),
    )
}

private fun SavedClimb.page(): StairsPageDomain = when {
    pay != null -> StairsPageDomain.Paid(pay.toDomain())
    shop != null -> StairsPageDomain.Shop(shop.toDomain())
    top -> StairsPageDomain.TopOfTheStairs
    else -> StairsPageDomain.Playing
}

private fun SavedPay.toDomain() =
    PayDomain(stair = stair, hands = hands, interest = interest, charms = charms)

private fun SavedShop.toDomain() = ShopDomain(
    charms = allNamed<CharmDomain>(charms),
    treats = allNamed<TreatDomain>(treats),
    lessons = allNamed<HandKindDomain>(lessons),
    looks = looks,
)

private fun SavedCard.toDomain(): CardDomain? {
    val rank = named<RankDomain>(rank) ?: return null
    val suit = named<HeroDomain>(suit) ?: return null
    return CardDomain(
        id = id,
        rank = rank,
        suit = suit,
        trim = named<TrimDomain>(trim),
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
