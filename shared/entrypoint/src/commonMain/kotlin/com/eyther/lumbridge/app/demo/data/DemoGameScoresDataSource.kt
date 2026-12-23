package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.model.GameScoreDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DemoGameScoresDataSource(private val store: DemoHouseholdStore) : GameScoresDataSource {
    override fun stream() = store.gameScores.map { AppResult.Success(it) }

    override suspend fun send(game: GameDomain, best: Int) = safeCall {
        val score = GameScoreDomain(game = game, userId = store.context.userId, best = best)
        store.gameScores.update { scores ->
            scores.replacing(item = score) { it.game == game && it.userId == score.userId }
        }
    }
}
