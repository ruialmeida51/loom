package com.eyther.lumbridge.games.nestguard.data.local.mapper

import com.eyther.lumbridge.games.nestguard.data.local.model.SavedClimb
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedHero
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedNest
import com.eyther.lumbridge.games.nestguard.domain.model.ClimbDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain

internal fun NestSaveDomain.toSaved(): SavedNest = SavedNest(
    buttons = progress.buttons,
    heroes = progress.heroes.entries.associate { (hero, state) -> hero.name to state.toSaved() },
    team = progress.team.map { it.name },
    found = progress.found.map { it.name },
    room = progress.room.name,
    wave = progress.wave,
    helpers = progress.helpers.map { it.name },
    offer = progress.offer.map { it.name },
    fixes = progress.fixes.map { it.name },
    choosingFix = progress.choosingFix,
    finished = progress.finished,
    springCleans = progress.springCleans,
    twist = progress.twist?.name,
    scene = progress.scene?.name,
    spots = progress.spots.mapValues { (_, heroes) ->
        heroes.entries.associate { (hero, spot) -> hero.name to listOf(spot.column, spot.row) }
    },
    climb = progress.climb?.toSaved(),
    earnedUntil = earnedUntil.epochSeconds,
)

private fun HeroProgressDomain.toSaved() = SavedHero(
    level = level,
    tricks = tricks.map { it.name },
    gear = gear.values.map { it.name },
)

private fun ClimbDomain.toSaved() = SavedClimb(
    floor = floor,
    best = best,
    climbing = climbing,
    helpers = helpers.map { it.name },
)
