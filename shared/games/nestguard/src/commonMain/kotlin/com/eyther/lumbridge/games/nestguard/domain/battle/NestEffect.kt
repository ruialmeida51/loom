package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain

/** Something to show for a moment. It changes nothing. */
sealed interface NestEffect {
    data class Spine(val from: BoardSpot, val to: BoardSpot, val delay: Float = 0f) : NestEffect
    data class Steam(val at: BoardSpot, val radius: Float) : NestEffect
    data class Beam(val from: BoardSpot, val to: BoardSpot) : NestEffect
    data class Sweep(val from: BoardSpot, val radius: Float) : NestEffect
    data class FoeBeaten(val kind: FoeKindDomain, val at: BoardSpot) : NestEffect
    data class LevelUp(val hero: HeroDomain, val at: BoardSpot) : NestEffect

    /** @param tapped the player set it off, so it was stronger. */
    data class BigMove(
        val hero: HeroDomain,
        val at: BoardSpot,
        val tapped: Boolean,
    ) : NestEffect
}
