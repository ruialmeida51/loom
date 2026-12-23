package com.eyther.lumbridge.games.common.domain.datasource

import com.eyther.lumbridge.games.common.domain.model.GameDomain
import kotlinx.coroutines.flow.Flow

/** The best of whoever is signed in. It is kept on the phone until the home has been told. */
interface OwnBestsDataSource {
    fun stream(): Flow<Map<GameDomain, Int>>

    /** Those the home has not been told about yet. */
    fun streamUnsent(): Flow<Map<GameDomain, Int>>

    /** Nothing changes unless [best] is a new best. */
    suspend fun keep(game: GameDomain, best: Int)

    suspend fun markSent(bests: Map<GameDomain, Int>)
}
