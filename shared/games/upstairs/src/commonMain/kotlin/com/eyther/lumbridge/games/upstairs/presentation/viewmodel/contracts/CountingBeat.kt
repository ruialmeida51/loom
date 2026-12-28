package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

// These two are here because something on the board moves for just as long.
internal const val HELD_SECONDS = 0.4f
internal const val FLYING_SECONDS = 0.24f

/** The moments of a played hand, in this order. */
enum class CountingBeat {
    // The cards go down one by one.
    LANDING,
    // One thing after another makes it worth more.
    COUNTING,
    // It holds its breath.
    HELD,
    // Points and multiplier have come together.
    TOTALLED,
    // The score is on its way to whoever guards the stair.
    FLYING,
    HIT,
}
