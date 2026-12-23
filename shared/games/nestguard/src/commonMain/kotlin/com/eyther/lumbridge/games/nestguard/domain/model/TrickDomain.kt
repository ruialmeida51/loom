package com.eyther.lumbridge.games.nestguard.domain.model

/** The six tricks of each hero: three pairs, and one of each pair at a time. */
enum class TrickDomain(val hero: HeroDomain, val pair: Int) {
    ROLLING_BOIL(hero = HeroDomain.PIP, pair = 0),
    WHISTLE(hero = HeroDomain.PIP, pair = 0),
    DOUBLE_SPOUT(hero = HeroDomain.PIP, pair = 1),
    SCALDING(hero = HeroDomain.PIP, pair = 1),
    TEA_FOR_EVERYONE(hero = HeroDomain.PIP, pair = 2),
    FULL_KETTLE(hero = HeroDomain.PIP, pair = 2),
    TWO_SPINES(hero = HeroDomain.MOSS, pair = 0),
    LONG_SPINES(hero = HeroDomain.MOSS, pair = 0),
    PRICKLY(hero = HeroDomain.MOSS, pair = 1),
    GROWTH_SPURT(hero = HeroDomain.MOSS, pair = 1),
    SHARP_EYE(hero = HeroDomain.MOSS, pair = 2),
    IN_BLOOM(hero = HeroDomain.MOSS, pair = 2),
    WARM_GLOW(hero = HeroDomain.WICK, pair = 0),
    WIDE_SHADE(hero = HeroDomain.WICK, pair = 0),
    NIGHT_LIGHT(hero = HeroDomain.WICK, pair = 1),
    BRIGHT_SPARK(hero = HeroDomain.WICK, pair = 1),
    FAIRY_LIGHTS(hero = HeroDomain.WICK, pair = 2),
    SPOTLIGHT(hero = HeroDomain.WICK, pair = 2),
    LONG_SWEEP(hero = HeroDomain.BRAM, pair = 0),
    STIFF_BRISTLES(hero = HeroDomain.BRAM, pair = 0),
    DUSTPAN(hero = HeroDomain.BRAM, pair = 1),
    QUICK_FEET(hero = HeroDomain.BRAM, pair = 1),
    CLEAN_SWEEP(hero = HeroDomain.BRAM, pair = 2),
    TEAM_PLAYER(hero = HeroDomain.BRAM, pair = 2),
}
