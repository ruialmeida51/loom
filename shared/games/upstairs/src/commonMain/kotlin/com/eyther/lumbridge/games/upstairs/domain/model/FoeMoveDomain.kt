package com.eyther.lumbridge.games.upstairs.domain.model

/** What a foe does next. It is always shown before it happens. */
sealed interface FoeMoveDomain {
    data class Hit(val damage: Int, val times: Int = 1) : FoeMoveDomain
    data class Block(val amount: Int) : FoeMoveDomain
    data class GetAngry(val amount: Int) : FoeMoveDomain

    /** The player hits less hard for this many turns. */
    data class Weaken(val turns: Int) : FoeMoveDomain

    /** The player is hit harder for this many turns. */
    data class Stare(val turns: Int) : FoeMoveDomain
    data class ThrowFluff(val cards: Int) : FoeMoveDomain
    data class Call(val foe: FoeDomain) : FoeMoveDomain
    data object Inhale : FoeMoveDomain
    data object CopyYou : FoeMoveDomain
}
