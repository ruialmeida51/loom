package com.eyther.lumbridge.games.nestguard.data.local.mapper

import com.eyther.lumbridge.games.nestguard.data.local.model.SavedClimb
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedHero
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedNest
import com.eyther.lumbridge.games.nestguard.domain.model.ClimbDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.SpotDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.time.Instant

internal fun SavedNest.toDomain(): NestSaveDomain {
    val start = NestProgressDomain()
    return NestSaveDomain(
        progress = NestProgressDomain(
            buttons = buttons,
            heroes = HeroDomain.entries.associateWith { hero ->
                heroes[hero.name]?.toDomain() ?: HeroProgressDomain()
            },
            team = named<HeroDomain>(team).ifEmpty { start.team },
            found = named<GearDomain>(found).toSet(),
            room = named<RoomDomain>(room) ?: start.room,
            wave = wave,
            helpers = named<HelperDomain>(helpers),
            offer = named<HelperDomain>(offer),
            fixes = named<HouseFixDomain>(fixes).toSet(),
            choosingFix = choosingFix,
            finished = finished,
            springCleans = springCleans,
            twist = named<TwistDomain>(twist),
            scene = named<StorySceneDomain>(scene),
            spots = spots.mapValues { (_, heroes) -> spots(heroes) },
            climb = climb?.toDomain(),
        ),
        earnedUntil = Instant.fromEpochSeconds(earnedUntil),
    )
}

private fun SavedHero.toDomain() = HeroProgressDomain(
    level = level,
    tricks = named<TrickDomain>(tricks).toSet(),
    gear = named<GearDomain>(gear).associateBy(GearDomain::slot),
)

private fun SavedClimb.toDomain() = ClimbDomain(
    floor = floor,
    best = best,
    climbing = climbing,
    helpers = named<HelperDomain>(helpers),
)

private fun spots(heroes: Map<String, List<Int>>): Map<HeroDomain, SpotDomain> =
    heroes.mapNotNull { (name, place) ->
        val hero = named<HeroDomain>(name)
        if (hero == null || place.size != 2) return@mapNotNull null
        hero to SpotDomain(column = place.first(), row = place.last())
    }.toMap()

// A name this version does not know is left out.
private inline fun <reified T : Enum<T>> named(names: List<String>): List<T> =
    names.mapNotNull { name -> named<T>(name) }

private inline fun <reified T : Enum<T>> named(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }
