package com.eyther.lumbridge.games.sockmatch.data.local.mapper

import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedCat
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedSock
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedSocks
import com.eyther.lumbridge.games.sockmatch.data.local.model.SavedWash
import com.eyther.lumbridge.games.sockmatch.domain.model.SleepingCatDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain

// Goes up when a wash that is half done can no longer be carried on.
internal const val EDITION = 2

internal fun SockProgressDomain.toSaved(): SavedSocks = SavedSocks(
    nextWash = nextWash,
    buttons = buttons,
    mostFolds = mostFolds,
    drawer = drawer.mapKeys { (kind, _) -> kind.name },
    things = things.map { it.name },
    rares = rares.map { it.name },
    wash = wash?.toSaved(),
    endlessWash = endlessWash?.toSaved(),
)

private fun WashDomain.toSaved() = SavedWash(
    edition = EDITION,
    number = number,
    endless = endless,
    seed = seed,
    pile = pile.map(SockDomain::toSaved),
    line = line.map(SockDomain::toSaved),
    chair = chair.map(SockDomain::toSaved),
    nextId = nextId,
    loads = loads,
    cat = cat?.toSaved(),
    helpers = helpers.mapKeys { (helper, _) -> helper.name },
    folds = folds,
    streak = streak,
    sinceFold = sinceFold,
    points = points,
    buttons = buttons,
    fullLines = fullLines,
    taken = taken,
    rare = rare?.name,
)

private fun SockDomain.toSaved() = SavedSock(
    id = id,
    kind = kind.name,
    gold = gold,
    x = x,
    y = y,
    layer = layer,
    turn = turn,
    insideOut = insideOut,
    tiedTo = tiedTo,
    ice = ice,
    shy = shy,
    rare = rare?.name,
)

private fun SleepingCatDomain.toSaved() = SavedCat(x = x, y = y, foldsLeft = foldsLeft)
