package com.eyther.lumbridge.games.nestguard.domain.usecase

import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.AwayDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import kotlin.time.Instant

private const val SHORTEST_MINUTES = 2L

/** Works out what the heroes collected alone. Null when it was too short a while to mention. */
class GetAwayUseCase {
    operator fun invoke(save: NestSaveDomain, now: Instant): AwayDomain? {
        val minutes = (now - save.earnedUntil).inWholeMinutes
        val buttons = NestRules(save.progress).away(minutes)
        val started = save.progress.scene != StorySceneDomain.OPENING
        if (!started || minutes < SHORTEST_MINUTES || buttons < 1) return null
        return AwayDomain(minutes = minutes, buttons = buttons)
    }
}
