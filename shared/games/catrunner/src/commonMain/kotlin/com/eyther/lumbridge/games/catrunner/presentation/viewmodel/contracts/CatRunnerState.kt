package com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.EscapeOutcomeDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun

/**
 * @param ready false until the save has been read.
 * @param run the one on the board, which moves on by itself. It stays there under the [outcome].
 * @param part how much of the way is behind the cat.
 * @param paused it waits for a tap.
 * @param taken the power the cat has just found, for a short note about it.
 */
data class CatRunnerState(
    val ready: Boolean = false,
    val progress: CatProgressDomain = CatProgressDomain(),
    val run: EscapeRun? = null,
    val part: Float = 0f,
    val fish: Int = 0,
    val secrets: Int = 0,
    val paused: Boolean = false,
    val outcome: EscapeOutcomeDomain? = null,
    val taken: PowerDomain? = null,
)
