package com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.games.hub.domain.model.GameHighScoresDomain

/** @param highScores one for each game, and empty until they have loaded. */
data class GamesState(
    val soundOn: Boolean = true,
    val musicOn: Boolean = true,
    val highScores: List<GameHighScoresDomain> = emptyList(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
) {
    val anythingHeard: Boolean = soundOn || musicOn
}
