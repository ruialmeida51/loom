package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain

/** Steam or a sweep of the broom, which has done its work and is only seen. */
class StormPuff internal constructor(
    val weapon: StormWeaponDomain,
    val evolved: Boolean,
    val x: Float,
    val y: Float,
    val reach: Float,
    val side: Int,
    internal val life: Float,
) {
    internal var age = 0f
    val part: Float get() = (age / life).coerceIn(0f, 1f)
}
