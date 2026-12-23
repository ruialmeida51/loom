package com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun

/**
 * @param ready false until the save has been read.
 * @param run the one on the board, which moves on by itself. It stays there under the [outcome].
 * @param paused it waits for a tap.
 */
data class CatRunnerState(
    val ready: Boolean = false,
    val progress: CatProgressDomain = CatProgressDomain(),
    val run: RoofRun? = null,
    val metres: Int = 0,
    val points: Int = 0,
    val fish: Int = 0,
    val paused: Boolean = false,
    val outcome: RunOutcomeDomain? = null,
    val notice: RunNotice? = null,
)
