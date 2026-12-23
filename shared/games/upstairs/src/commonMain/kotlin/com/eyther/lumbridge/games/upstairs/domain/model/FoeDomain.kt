package com.eyther.lumbridge.games.upstairs.domain.model

enum class FoeDomain(val size: FoeSizeDomain) {
    UNDER_BED_THING(FoeSizeDomain.SMALL),
    TOOTHED_SOCK(FoeSizeDomain.SMALL),
    SUSPICIOUS_PLUSH(FoeSizeDomain.SMALL),
    POLITE_GHOST(FoeSizeDomain.SMALL),
    HAUNTED_CABINET(FoeSizeDomain.BIG),
    OLD_LIGHTS(FoeSizeDomain.BIG),
    BIG_BUN(FoeSizeDomain.BOSS),
    LEFT_SOCK(FoeSizeDomain.BOSS),
    DUKE_DUSTIN(FoeSizeDomain.BOSS),
}
