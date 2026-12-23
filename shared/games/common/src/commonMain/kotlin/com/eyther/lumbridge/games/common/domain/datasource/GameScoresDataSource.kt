package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import kotlinx.coroutines.flow.Flow

/** The high scores at home, which everybody there can see. */
interface GameScoresDataSource {
    fun stream(): Flow<AppResult<List<GameScoreDomain>>>

    /** A [best] lower than what is there already changes nothing. */
    suspend fun send(game: GameDomain, best: Int): AppResult<Unit>
}
