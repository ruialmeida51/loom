package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import kotlinx.coroutines.flow.flowOf

class ScoresFixture(
    private val result: AppResult<List<GameScoreDomain>>,
) : GameScoresDataSource {
    override fun stream() = flowOf(result)

    override suspend fun send(game: GameDomain, best: Int) = AppResult.Success(Unit)
}
