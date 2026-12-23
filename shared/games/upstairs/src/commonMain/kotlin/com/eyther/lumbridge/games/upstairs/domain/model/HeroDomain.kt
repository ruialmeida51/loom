package com.eyther.lumbridge.games.upstairs.domain.model

/** @param suit the colour this hero is offered most. */
enum class HeroDomain(val suit: SuitDomain) {
    MOSS(SuitDomain.PRICKLE),
    PIP(SuitDomain.TEA),
    WICK(SuitDomain.LIGHT),
    BRAM(SuitDomain.SWEEP),
}
