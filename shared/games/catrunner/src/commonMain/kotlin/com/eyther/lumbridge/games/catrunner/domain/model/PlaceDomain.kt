package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * What the cat runs through, in this order and then round again. Each plays in its own way.
 *
 * @param district what it looks like the first time round, and [later] every other time.
 */
enum class PlaceDomain(val district: DistrictDomain, val later: DistrictDomain) {
    // Chimneys, and nothing else to learn.
    ROOFTOPS(district = DistrictDomain.OLD_TOWN, later = DistrictDomain.FILM),

    // Washing hangs over the roofs, and there it is better not to jump.
    GARDENS(district = DistrictDomain.GARDENS, later = DistrictDomain.HAUNTED),

    // Awnings throw the cat on to the next one.
    MARKET(district = DistrictDomain.MARKET, later = DistrictDomain.ARCADE),

    // Crates on cranes go up and down.
    HARBOUR(district = DistrictDomain.HARBOUR, later = DistrictDomain.SPACE),

    // Ice makes the cat faster than it meant to be.
    SNOW(district = DistrictDomain.SNOW, later = DistrictDomain.SNOW),
}
