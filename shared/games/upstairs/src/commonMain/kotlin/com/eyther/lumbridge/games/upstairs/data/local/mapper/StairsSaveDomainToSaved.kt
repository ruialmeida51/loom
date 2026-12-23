package com.eyther.lumbridge.games.upstairs.data.local.mapper

import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCard
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedClimb
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.name

internal fun StairsSaveDomain.toSaved(): SavedStairs = SavedStairs(
    hero = record.hero.name,
    unlocked = record.unlocked.map { it.name },
    best = record.best,
    beaten = record.beaten,
    bosses = record.bosses,
    highestMultiplier = record.highestMultiplier,
    hardestHit = record.hardestHit,
    keepsakesFound = record.keepsakesFound,
    highestFloor = record.highestFloor,
    wins = record.wins,
    creaks = record.creaks,
    dailyDay = record.daily?.day?.toString(),
    dailyStairs = record.daily?.stairs ?: 0,
    climb = climb?.toSaved(),
)

private fun ClimbDomain.toSaved() = SavedClimb(
    hero = hero.name,
    seed = seed,
    life = life,
    mostLife = mostLife,
    deck = deck.map { SavedCard(card = it.card.name, sharp = it.sharp) },
    rooms = rooms.map { row -> row.map { it.name } },
    path = path,
    keepsakes = keepsakes.map { it.name },
    buttons = buttons,
    floor = floor,
    stairs = stairs,
    creaks = creaks,
    day = day?.toString(),
    endless = endless,
    photographUsed = photographUsed,
)
