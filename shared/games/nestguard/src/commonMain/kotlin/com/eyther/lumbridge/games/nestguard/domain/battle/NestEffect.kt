package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain

/** Something the board shows and forgets. It changes nothing. */
sealed interface NestEffect {
    data class Spine(val from: BoardSpot, val to: BoardSpot, val big: Boolean) : NestEffect
    data class Steam(
        val from: BoardSpot,
        val at: BoardSpot,
        val radius: Float,
        val big: Boolean,
    ) : NestEffect
    data class Beam(val from: BoardSpot, val to: BoardSpot) : NestEffect
    data class Sweep(val from: BoardSpot, val radius: Float) : NestEffect

    /** Only for a hit worth a number. */
    data class Hit(val at: BoardSpot, val damage: Int) : NestEffect
    data class Beaten(val at: BoardSpot, val dust: DustDomain, val reward: Int) : NestEffect
    data class GotIn(val dust: DustDomain, val lives: Int) : NestEffect
    data class Patched(val at: BoardSpot) : NestEffect

    data class Built(val at: BoardSpot, val helper: HelperDomain) : NestEffect
    data class Better(val at: BoardSpot, val way: WayDomain?) : NestEffect
    data class Sold(val at: BoardSpot, val buttons: Int) : NestEffect

    data class WaveCame(val number: Int, val early: Int) : NestEffect
    data class Met(val dust: DustDomain) : NestEffect
    data class BossTrick(val dust: DustDomain, val at: BoardSpot) : NestEffect
    data class Cast(val power: PowerDomain, val at: BoardSpot) : NestEffect
    data class Woken(val at: BoardSpot) : NestEffect
    data class DoorstopBroke(val at: BoardSpot) : NestEffect
}
