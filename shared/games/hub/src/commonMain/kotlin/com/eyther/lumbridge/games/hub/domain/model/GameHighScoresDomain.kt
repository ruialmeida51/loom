package com.eyther.lumbridge.games.hub.domain.model

import com.eyther.lumbridge.games.common.domain.model.GameDomain

/** @param scores the best one first, and empty until somebody at home has played. */
data class GameHighScoresDomain(val game: GameDomain, val scores: List<HighScoreDomain>)
