package com.eyther.lumbridge.games.sockmatch.data.local.mapper

import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedCat
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedSock
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedSocks
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedWash
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SleepingCatDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

internal fun SavedSocks.toDomain(): SockProgressDomain = SockProgressDomain(
    nextWash = nextWash,
    buttons = buttons,
    mostFolds = mostFolds,
    drawer = byName<SockKindDomain>(drawer),
    things = things.mapNotNull { name -> named<LaunderetteThingDomain>(name) }.toSet(),
    rares = rares.mapNotNull { name -> named<RareSockDomain>(name) }.toSet(),
    wash = wash?.let { saved -> if (saved.isOutdated) null else saved.toDomain() },
    endlessWash = endlessWash?.toDomain(),
)

// A short line used to be a long one, and too much hangs on it already.
private val SavedWash.isOutdated: Boolean
    get() = edition < EDITION && SockTuning.isLimited(number)

private fun SavedWash.toDomain() = WashDomain(
    number = number,
    endless = endless,
    seed = seed,
    pile = pile.map(SavedSock::toDomain),
    line = line.map(SavedSock::toDomain),
    chair = chair.map(SavedSock::toDomain),
    nextId = nextId,
    loads = loads,
    cat = cat?.toDomain(),
    helpers = byName<SockHelperDomain>(helpers),
    folds = folds,
    streak = streak,
    sinceFold = sinceFold,
    points = points,
    buttons = buttons,
    fullLines = fullLines,
    taken = taken,
    rare = rare?.let { name -> named<RareSockDomain>(name) },
)

// A pattern this version does not know would leave a set that never folds, so it becomes another.
private fun SavedSock.toDomain() = SockDomain(
    id = id,
    kind = named<SockKindDomain>(kind) ?: SockKindDomain.STRIPES,
    gold = gold,
    x = x,
    y = y,
    layer = layer,
    turn = turn,
    insideOut = insideOut,
    tiedTo = tiedTo,
    ice = ice,
    shy = shy,
    rare = rare?.let { name -> named<RareSockDomain>(name) },
)

private fun SavedCat.toDomain() = SleepingCatDomain(x = x, y = y, foldsLeft = foldsLeft)

private inline fun <reified T : Enum<T>> byName(counts: Map<String, Int>): Map<T, Int> =
    counts.mapNotNull { (name, count) -> named<T>(name)?.let { it to count } }.toMap()

private inline fun <reified T : Enum<T>> named(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }
