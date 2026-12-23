package com.eyther.lumbridge.games.common.domain.usecase

import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain

/** Remembers how well a game went. Sending it home happens separately, so play never waits. */
class KeepBestUseCase(private val ownBestsDataSource: OwnBestsDataSource) {
    suspend operator fun invoke(game: GameDomain, best: Int) {
        if (best > 0) ownBestsDataSource.keep(game = game, best = best)
    }
}
