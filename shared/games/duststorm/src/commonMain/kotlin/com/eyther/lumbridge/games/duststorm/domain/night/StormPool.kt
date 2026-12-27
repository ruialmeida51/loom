package com.eyther.lumbridge.games.duststorm.domain.night

/** Coffee on the floor. It burns whoever stands in it. */
class StormPool internal constructor(
    x: Float,
    y: Float,
    val reach: Float,
    val evolved: Boolean,
    internal val life: Float,
    internal val harm: Float,
) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var age: Float = 0f
        internal set
    internal var burnsIn = 0f

    // From 0 to 1, for how much of its time is over.
    val part: Float get() = (age / life).coerceIn(0f, 1f)
}
