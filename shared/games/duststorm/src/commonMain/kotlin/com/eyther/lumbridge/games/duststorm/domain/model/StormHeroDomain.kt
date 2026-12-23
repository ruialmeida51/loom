package com.eyther.lumbridge.games.duststorm.domain.model

enum class StormHeroDomain(val weapon: StormWeaponDomain) {
    MOSS(StormWeaponDomain.SPINES),
    PIP(StormWeaponDomain.STEAM),
    WICK(StormWeaponDomain.LIGHT),
    BRAM(StormWeaponDomain.BROOM),
}
