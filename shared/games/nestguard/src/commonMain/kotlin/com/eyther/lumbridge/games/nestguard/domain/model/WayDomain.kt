package com.eyther.lumbridge.games.nestguard.domain.model

/** What a helper can become at the top. One of the two, until the level is over. */
enum class WayDomain(val helper: HelperDomain) {
    NEEDLE_STORM(HelperDomain.MOSS),
    BIG_THORN(HelperDomain.MOSS),
    PRESSURE(HelperDomain.PIP),
    TEA_RAIN(HelperDomain.PIP),
    LIGHTHOUSE(HelperDomain.WICK),
    NIGHT_LIGHT(HelperDomain.WICK),
    DOORSTOP(HelperDomain.BRAM),
    WHIRL(HelperDomain.BRAM),
    ;

    companion object {
        fun of(helper: HelperDomain): List<WayDomain> = entries.filter { it.helper == helper }
    }
}
