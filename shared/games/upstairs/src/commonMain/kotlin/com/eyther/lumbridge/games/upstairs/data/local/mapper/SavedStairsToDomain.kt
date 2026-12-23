package com.eyther.lumbridge.games.upstairs.data.local.mapper

import com.eyther.lumbridge.games.upstairs.data.local.model.SavedCard
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedClimb
import com.eyther.lumbridge.games.upstairs.data.local.model.SavedStairs
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import kotlinx.datetime.LocalDate

internal fun SavedStairs.toDomain(): StairsSaveDomain = StairsSaveDomain(
    record = StairsRecordDomain(
        hero = named<HeroDomain>(hero) ?: HeroDomain.MOSS,
        unlocked = unlocked.mapNotNull { named<UnlockDomain>(it) }.toSet(),
        best = best,
        beaten = beaten,
        bosses = bosses,
        highestMultiplier = highestMultiplier,
        hardestHit = hardestHit,
        keepsakesFound = keepsakesFound,
        highestFloor = highestFloor,
        wins = wins,
        creaks = creaks,
        daily = dailyDay?.let { day ->
            DailyClimbDomain(day = LocalDate.parse(day), stairs = dailyStairs)
        },
    ),
    climb = climb?.toDomain(),
)

// A climb this version cannot make whole is left out. Its records are kept.
private fun SavedClimb.toDomain(): ClimbDomain? {
    val hero = named<HeroDomain>(hero) ?: return null
    val doors = rooms.map { row -> row.map { named<DoorDomain>(it) ?: return null } }
    val whole = doors.size == ROWS && doors.all { it.size == StairsTuning.LANES }
    if (!whole || path.size > ROWS || path.any { it !in 0 until StairsTuning.LANES }) return null
    return ClimbDomain(
        hero = hero,
        seed = seed,
        life = life,
        mostLife = mostLife,
        deck = deck.mapNotNull { it.toDomain() },
        keepsakes = keepsakes.mapNotNull { named<KeepsakeDomain>(it) },
        buttons = buttons,
        floor = floor,
        rooms = doors,
        path = path,
        stairs = stairs,
        creaks = creaks,
        day = day?.let(LocalDate::parse),
        endless = endless,
        photographUsed = photographUsed,
    )
}

private fun SavedCard.toDomain(): HeldCardDomain? {
    val card = named<CardDomain>(card) ?: return null
    return HeldCardDomain(card = card, sharp = sharp)
}

private inline fun <reified T : Enum<T>> named(name: String?): T? =
    enumValues<T>().firstOrNull { it.name == name }

private const val ROWS = 4
