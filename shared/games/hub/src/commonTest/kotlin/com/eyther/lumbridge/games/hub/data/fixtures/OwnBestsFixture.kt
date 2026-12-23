package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import kotlinx.coroutines.flow.flowOf

class OwnBestsFixture(private val bests: Map<GameDomain, Int>) : OwnBestsDataSource {
    override fun stream() = flowOf(bests)

    override fun streamUnsent() = flowOf(bests)

    override suspend fun keep(game: GameDomain, best: Int) = Unit

    override suspend fun markSent(game: GameDomain, best: Int) = Unit
}
