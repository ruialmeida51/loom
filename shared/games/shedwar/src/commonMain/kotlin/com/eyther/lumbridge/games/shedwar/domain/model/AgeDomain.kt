package com.eyther.lumbridge.games.shedwar.domain.model


enum class AgeDomain(val special: SpecialDomain) {
    STONE(SpecialDomain.BOULDERS),
    HAUNT(SpecialDomain.MIDNIGHT),
    PAWS(SpecialDomain.TEA_BREAK),
    ARCADE(SpecialDomain.TURBO),
    STARS(SpecialDomain.ABDUCTION);

    val next: AgeDomain? get() = entries.getOrNull(ordinal + 1)
}
