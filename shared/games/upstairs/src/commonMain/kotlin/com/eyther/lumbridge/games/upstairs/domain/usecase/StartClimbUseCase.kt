package com.eyther.lumbridge.games.upstairs.domain.usecase

import com.eyther.lumbridge.games.upstairs.domain.climb.newClimb
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import kotlin.time.Clock

/** Starts a climb on stairs nobody has seen before. */
class StartClimbUseCase {
    operator fun invoke(record: StairsRecordDomain): ClimbDomain = newClimb(
        hero = record.hero,
        seed = Clock.System.now().toEpochMilliseconds().toInt(),
        locked = record.locked,
        trouble = minOf(record.trouble, record.mostTrouble(record.hero)),
    )
}
