package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import kotlinx.datetime.LocalDate

/** Starts the climb of [day], which is the same house for everyone. */
class StartDailyClimbUseCase {
    operator fun invoke(record: StairsRecordDomain, day: LocalDate): ClimbDomain = newClimb(
        hero = record.hero,
        creaks = record.creaks,
        seed = day.toEpochDays().toInt() * DAYS_APART,
        day = day,
    )

    private companion object {
        // Days next to each other would otherwise start with much the same luck.
        const val DAYS_APART = 7919
    }
}
