package com.eyther.lumbridge.games.duststorm.domain.night

/** Something thrown at the hero. */
class StormSpit internal constructor(
    x: Float,
    y: Float,
    internal val speedX: Float,
    internal val speedY: Float,
    internal val harm: Float,
) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var age: Float = 0f
        internal set
}
