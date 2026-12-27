package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

/**
 * Something that has done its work and is only seen.
 *
 * @param weapon what it came from, or null when it was no weapon at all.
 * @param facing where it points, in radians.
 */
class StormPuff internal constructor(
    val weapon: StormWeaponDomain?,
    val evolved: Boolean,
    val x: Float,
    val y: Float,
    val reach: Float,
    internal val life: Float,
    val side: Int = 0,
    val facing: Float = 0f,
) {
    internal var age = 0f
    val part: Float get() = (age / life).coerceIn(0f, 1f)
}
