package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart

class ScoresFixture(
    private val result: AppResult<List<GameScoreDomain>>,
) : GameScoresDataSource {
    var loads = 0

    override fun stream() = flowOf(result).onStart { loads++ }

    override suspend fun send(game: GameDomain, best: Int) = AppResult.Success(Unit)
}
