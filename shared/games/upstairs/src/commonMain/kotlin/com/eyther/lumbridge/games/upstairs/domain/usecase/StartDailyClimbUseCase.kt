package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import kotlinx.datetime.LocalDate

/**
 * Starts the climb of [day]. It is the same for everyone at home: the same hero, guards, rules
 * and shops, with every charm for sale, whatever each of them has unlocked.
 */
class StartDailyClimbUseCase {
    operator fun invoke(day: LocalDate): ClimbDomain = newClimb(
        hero = heroOf(day),
        seed = day.toEpochDays().toInt() * DAYS_APART,
        day = day,
    )

    /** They take turns. */
    fun heroOf(day: LocalDate): HeroDomain =
        HeroDomain.entries[(day.toEpochDays() % HeroDomain.entries.size).toInt()]

    private companion object {
        // Days next to each other would otherwise start with much the same luck.
        const val DAYS_APART = 7919
    }
}
