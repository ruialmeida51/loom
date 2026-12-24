package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain

/** Something said over the board, a few words at a time. */
@Stable
sealed interface NestNote {
    data object Build : NestNote
    data object Start : NestNote
    data object Paused : NestNote
    data class HelperJoined(val helper: HelperDomain) : NestNote
    data class PowerJoined(val power: PowerDomain) : NestNote
    data class PickWay(val helper: HelperDomain) : NestNote
    data class Aim(val power: PowerDomain) : NestNote
    data class Met(val dust: DustDomain) : NestNote
}
