package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain

/** A short message over the board. */
sealed interface NestNotice {
    data class News(val news: NestNewsDomain) : NestNotice
    data class NotEnoughButtons(val hero: HeroDomain, val missing: Double) : NestNotice
    data class MoveCharging(val hero: HeroDomain) : NestNotice
    data object StandBesideThePath : NestNotice
    data class CollectedAlone(val buttons: Double) : NestNotice
}
