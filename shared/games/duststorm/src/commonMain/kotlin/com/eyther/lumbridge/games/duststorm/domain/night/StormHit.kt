package com.eyther.lumbridge.games.duststorm.domain.night

/** Hurts somebody and pushes them away. */
internal typealias StormHit = (foe: StormFoe, harm: Float, pushX: Float, pushY: Float) -> Unit
