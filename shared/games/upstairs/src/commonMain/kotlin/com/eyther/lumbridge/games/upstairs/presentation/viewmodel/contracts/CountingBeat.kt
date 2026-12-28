package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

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
