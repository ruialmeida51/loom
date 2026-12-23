package com.eyther.lumbridge.games.duststorm.domain.night

/** What is left of something. Walking near it teaches the hero [worth]. */
class StormCrumb internal constructor(x: Float, y: Float, worth: Int) {
    var x: Float = x
        internal set
    var y: Float = y
        internal set
    var worth: Int = worth
        internal set

    // Above zero once it is on its way to the hero.
    internal var pulled = 0f
    internal var taken = false
}
