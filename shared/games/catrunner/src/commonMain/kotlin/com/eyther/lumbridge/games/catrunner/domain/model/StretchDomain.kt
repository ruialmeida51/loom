package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * One [place] on the way, from [start] to [end]. The last of it, after [chaseFrom], is a chase.
 *
 * @param index how many came before it.
 * @param lap how many times the cat has been through every place.
 */
data class StretchDomain(
    val index: Int,
    val place: PlaceDomain,
    val lap: Int,
    val start: Float,
    val chaseFrom: Float,
    val end: Float,
) {
    val district: DistrictDomain get() = if (lap % 2 == 0) place.district else place.later
}
