package com.eyther.lumbridge.games.upstairs.domain

import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeMoveDomain

// The moves each foe repeats, in order. Part of the tuning.
internal val FoeDomain.plan: List<FoeMoveDomain>
    get() = when (this) {
        FoeDomain.UNDER_BED_THING -> UnderBedThing
        FoeDomain.TOOTHED_SOCK -> ToothedSock
        FoeDomain.SUSPICIOUS_PLUSH -> SuspiciousPlush
        FoeDomain.POLITE_GHOST -> PoliteGhost
        FoeDomain.HAUNTED_CABINET -> HauntedCabinet
        FoeDomain.OLD_LIGHTS -> OldLights
        FoeDomain.BIG_BUN -> BigBun
        FoeDomain.LEFT_SOCK -> LeftSock
        FoeDomain.DUKE_DUSTIN -> DukeDustin
    }

private val UnderBedThing = listOf(
    FoeMoveDomain.Hit(damage = 7),
    FoeMoveDomain.Hit(damage = 5),
    FoeMoveDomain.Block(amount = 7),
)
private val ToothedSock = listOf(
    FoeMoveDomain.Hit(damage = 3, times = 2),
    FoeMoveDomain.Weaken(turns = 1),
    FoeMoveDomain.Hit(damage = 4, times = 2),
)
private val SuspiciousPlush = listOf(
    FoeMoveDomain.GetAngry(amount = 2),
    FoeMoveDomain.Hit(damage = 11),
    FoeMoveDomain.Block(amount = 9),
)
private val PoliteGhost = listOf(
    FoeMoveDomain.ThrowFluff(cards = 1),
    FoeMoveDomain.Hit(damage = 6),
    FoeMoveDomain.Hit(damage = 6),
)
private val HauntedCabinet = listOf(
    FoeMoveDomain.Inhale,
    FoeMoveDomain.Hit(damage = 16),
    FoeMoveDomain.Hit(damage = 6, times = 3),
    FoeMoveDomain.GetAngry(amount = 3),
)
private val OldLights = listOf(
    FoeMoveDomain.Stare(turns = 2),
    FoeMoveDomain.Hit(damage = 4, times = 4),
    FoeMoveDomain.ThrowFluff(cards = 2),
    FoeMoveDomain.Hit(damage = 5, times = 4),
)
private val BigBun = listOf(
    FoeMoveDomain.Call(foe = FoeDomain.UNDER_BED_THING),
    FoeMoveDomain.Hit(damage = 14),
    FoeMoveDomain.GetAngry(amount = 2),
    FoeMoveDomain.Hit(damage = 7, times = 2),
    FoeMoveDomain.Block(amount = 16),
)
private val LeftSock = listOf(
    FoeMoveDomain.Weaken(turns = 2),
    FoeMoveDomain.Hit(damage = 6, times = 3),
    FoeMoveDomain.CopyYou,
    FoeMoveDomain.Hit(damage = 22),
    FoeMoveDomain.ThrowFluff(cards = 2),
)
private val DukeDustin = listOf(
    FoeMoveDomain.Stare(turns = 2),
    FoeMoveDomain.Hit(damage = 9, times = 3),
    FoeMoveDomain.Call(foe = FoeDomain.SUSPICIOUS_PLUSH),
    FoeMoveDomain.GetAngry(amount = 4),
    FoeMoveDomain.Hit(damage = 30),
    FoeMoveDomain.Inhale,
)
