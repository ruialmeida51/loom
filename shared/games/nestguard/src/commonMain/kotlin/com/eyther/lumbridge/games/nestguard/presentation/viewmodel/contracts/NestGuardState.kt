package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.AwayDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain

/**
 * What the pages around the board show. The board itself reads the battle on every frame.
 *
 * @param rules null until the save has been read.
 * @param charges how ready each big move is, from 0 to 1.
 * @param line how far the story has been told.
 * @param offerLater the helpers wait behind a button.
 */
data class NestGuardState(
    val progress: NestProgressDomain = NestProgressDomain(),
    val rules: NestRules? = null,
    val charges: Map<HeroDomain, Float> = emptyMap(),
    val goal: GoalDomain? = null,
    val away: AwayDomain? = null,
    val notice: NestNotice? = null,
    val line: Int = 0,
    val offerLater: Boolean = false,
    val twist: TwistDomain = TwistDomain.WINDY,
    val speed: Int = 1,
)
