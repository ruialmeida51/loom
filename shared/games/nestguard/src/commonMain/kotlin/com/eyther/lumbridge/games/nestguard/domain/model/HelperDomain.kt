package com.eyther.lumbridge.games.nestguard.domain.model

/** Help for the room you are in. [hero] is the only one it is for, or null when it is for all. */
enum class HelperDomain(val hero: HeroDomain?) {
    STEAM(HeroDomain.PIP),
    SPINE(HeroDomain.MOSS),
    GLOW(HeroDomain.WICK),
    PUSH(HeroDomain.BRAM),
    LUNCH(hero = null),
    MUSIC(hero = null),
    POCKET(hero = null),
    WIND(hero = null),
    MAT(hero = null),
    PLAN(hero = null),
}
