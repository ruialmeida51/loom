package com.eyther.lumbridge.games.hub.data.fixtures

import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class OwnBestsFixture(private val bests: Map<GameDomain, Int>) : OwnBestsDataSource {
    var unsentWatchers = 0

    override fun stream() = flowOf(bests)

    override fun streamUnsent() = flow {
        unsentWatchers++
        try {
            emit(bests)
            awaitCancellation()
        } finally {
            unsentWatchers--
        }
    }

    override suspend fun keep(game: GameDomain, best: Int) = Unit

    override suspend fun markSent(bests: Map<GameDomain, Int>) = Unit
}
