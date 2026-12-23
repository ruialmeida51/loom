package com.eyther.lumbridge.games.catrunner.domain.model

/** @param y its height. Smaller is higher up. */
data class RoofDomain(
    val x: Float,
    val width: Float,
    val y: Float,
    val seed: Int,
    val district: DistrictDomain,
    val obstacles: List<ObstacleDomain> = emptyList(),
) {
    val end: Float get() = x + width
}
