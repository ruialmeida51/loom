package com.eyther.lumbridge.games.shedwar.domain.model

/**
 * @param quickest seconds it took to win each kind of feud.
 * @param bestStreet the most neighbours who gave up in one go.
 * @param street the one to carry on with. Null before it starts and after it is lost.
 */
data class ShedRecordDomain(
    val wins: Map<FeudDomain, Int> = emptyMap(),
    val quickest: Map<FeudDomain, Int> = emptyMap(),
    val bestStreet: Int = 0,
    val street: StreetDomain? = null,
) {
    // The street opens after the first neighbour gives up.
    val streetOpen: Boolean get() = wins.values.any { it > 0 }
}
