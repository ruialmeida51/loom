package com.eyther.lumbridge.games.catrunner.domain.model

import kotlin.math.sin

private const val SWAY_PACE = 2f

/**
 * @param y its height. Smaller is higher up.
 * @param sways how far it goes up and down from there.
 * @param section how many chases were over before it was reached.
 * @param chased the fishmonger throws things on to it.
 */
data class RoofDomain(
    val x: Float,
    val width: Float,
    val y: Float,
    val seed: Int,
    val kind: RoofKindDomain = RoofKindDomain.ROOF,
    val sways: Float = 0f,
    val section: Int = 0,
    val chased: Boolean = false,
    val obstacles: List<ObstacleDomain> = emptyList(),
) {
    val end: Float get() = x + width
    val middle: Float get() = x + width / 2

    /** Its height at a moment of the run. */
    fun heightAt(seconds: Float): Float =
        if (sways == 0f) y else y + sin(seconds * SWAY_PACE + seed) * sways
}
