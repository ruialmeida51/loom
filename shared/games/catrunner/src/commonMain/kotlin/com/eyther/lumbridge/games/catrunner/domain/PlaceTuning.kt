package com.eyther.lumbridge.games.catrunner.domain

/** What is special about a place, and what a chase pays. */
internal object PlaceTuning {
    const val AWNING_WIDTH = 116f

    // A lift is this many seconds long, and never shorter than that.
    const val LIFT_LASTS = 0.68f
    const val SHORTEST_LIFT = 173f

    // An awning throws for about this many seconds.
    const val THROWN_FOR = 0.8f
    const val SHORTEST_THROW = 0.5f
    const val LONGEST_THROW = 1.2f
    const val THROWN_ON_TO_ROOF = 0.3f

    const val LIFT_SWAYS = 20f
    const val ICE_FASTER = 0.2f
    const val ICE_STARTS = 1.6f
    const val ICE_WEARS_OFF = 1.4f

    const val ESCAPE_PAYS = 20
    const val ESCAPE_PAYS_MORE = 5
    const val ESCAPE_PAYS_MOST = 60
}
