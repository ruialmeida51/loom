package com.eyther.lumbridge.games.common.data.network.mapper

import com.eyther.lumbridge.games.common.data.mapper.gameOrNull
import com.eyther.lumbridge.games.common.data.network.model.response.GameScoreResponse
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain

/** Null for a game this version of the app does not have. */
internal fun GameScoreResponse.toDomainOrNull(): GameScoreDomain? =
    gameOrNull(game)?.let { GameScoreDomain(game = it, userId = userId, best = best) }
