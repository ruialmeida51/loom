package com.eyther.lumbridge.games.nestguard.data.local.mapper

import com.eyther.lumbridge.games.nestguard.data.local.model.SavedHelper
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedNest
import com.eyther.lumbridge.games.nestguard.data.local.model.SavedRun
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.WaveTuning
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

internal fun SavedNest.toDomain(): NestProgressDomain = NestProgressDomain(
    stars = known<LevelDomain>(levelStars, most = NestTuning.MOST_STARS),
    upgrades = known<UpgradeDomain>(upgrades, most = NestTuning.HIGHEST_RANK),
    told = told.mapNotNull { named<StorySceneDomain>(it) }.toSet(),
    met = met.mapNotNull { named<DustDomain>(it) }.toSet(),
    bestWaves = bestWaves.coerceAtLeast(0),
    run = run?.toDomainOrNull(),
)

// A round that no longer makes sense is let go, and its level is simply played again.
private fun SavedRun.toDomainOrNull(): NestRunDomain? {
    val known = level?.let { named<LevelDomain>(it) }
    if (level != null && known == null) return null
    if (lives !in 1..NestTuning.LIVES || wavesCome < 1) return null
    val place = if (known == null) PlaceDomain.Stairs else PlaceDomain.Level(known)
    val waves = WaveTuning.plan(place).waves
    if (waves != null && wavesCome >= waves) return null
    return NestRunDomain(
        place = place,
        wavesCome = wavesCome,
        lives = lives,
        buttons = buttons.coerceAtLeast(0),
        built = built.mapNotNull { it.toDomainOrNull() }.distinctBy { it.spot },
    )
}

private fun SavedHelper.toDomainOrNull(): BuiltDomain? {
    val known = named<HelperDomain>(helper) ?: return null
    val chosen = named<WayDomain>(way)
    val reached = level.coerceIn(1, NestTuning.HIGHEST_LEVEL)
    val goes = chosen?.helper == known && reached == NestTuning.HIGHEST_LEVEL
    return BuiltDomain(
        spot = spot,
        helper = known,
        level = reached,
        way = if (goes) chosen else null,
        paid = paid.coerceAtLeast(0),
    )
}

private inline fun <reified T : Enum<T>> known(
    saved: Map<String, Int>,
    most: Int,
): Map<T, Int> =
    saved.mapNotNull { (name, count) -> named<T>(name)?.let { it to count.coerceIn(1, most) } }
        .toMap()

// A name this version does not know is left out.
private inline fun <reified T : Enum<T>> named(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }
