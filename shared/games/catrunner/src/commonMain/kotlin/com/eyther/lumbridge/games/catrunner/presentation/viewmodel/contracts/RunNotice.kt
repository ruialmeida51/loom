package com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain

/** A short message over the run. */
@Stable
sealed interface RunNotice {
    data object HowTo : RunNotice
    data class Power(val power: PowerDomain) : RunNotice
    data class MissionDone(val mission: MissionDomain) : RunNotice
}
