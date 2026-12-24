package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.battle.NestResult
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain

/**
 * @param progress null until it has been read.
 * @param playing false once the player has left, or before a round begins.
 * @param scene the part of the story being told, which holds everything else still.
 * @param line how far it has been told.
 * @param glance null while nothing is played.
 * @param choice what opened around a spot.
 * @param armed goes off where the board is tapped next.
 * @param result null until a round is over.
 * @param newBest the stairs were never held for longer.
 */
data class NestGuardState(
    val progress: NestProgressDomain? = null,
    val playing: Boolean = false,
    val scene: StorySceneDomain? = null,
    val line: Int = 0,
    val glance: NestGlance? = null,
    val choice: SpotChoice? = null,
    val armed: PowerDomain? = null,
    val note: NestNote? = null,
    val result: NestResult? = null,
    val newBest: Boolean = false,
    val speed: Int = 1,
    val paused: Boolean = false,
)
