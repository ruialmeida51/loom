package com.eyther.lumbridge.games.catrunner.domain

/** How long a place is, what is special there, and what changes each time round. */
internal object PlaceTuning {
    const val LENGTH = 240 * RunTuning.METRE
    const val CHASE = 65 * RunTuning.METRE

    // How often the special thing of a place comes up once it has been shown alone.
    const val WASHING_CHANCE = 0.45f
    const val AWNING_CHANCE = 0.6f
    const val CRATE_CHANCE = 0.65f
    const val ICE_CHANCE = 0.7f

    // An awning is this many seconds wide, and it throws for about this many.
    const val AWNING_WIDTH = 0.42f
    const val THROWN_FOR = 0.8f
    const val SHORTEST_THROW = 0.5f
    const val LONGEST_THROW = 1.2f
    const val THROWN_ON_TO_ROOF = 0.3f

    const val CRATE_SWAYS = 32f
    const val ICE_FASTER = 0.26f
    const val ICE_STARTS = 1.6f
    const val ICE_WEARS_OFF = 1.4f

    // While the fishmonger throws, there is something to jump on every beat.
    const val CHASE_BEAT = 1.36f
    const val CHASE_BEAT_LATER = 1.24f
    const val ESCAPE_PAYS = 20
    const val ESCAPE_PAYS_MORE = 5
    const val ESCAPE_PAYS_MOST = 60

    // Every time round is a little faster, and obstacles start to come in pairs.
    const val LAP_FASTER = 0.05f
    const val FASTEST_LAP = 4f
    const val PAIR_CHANCE = 0.3f
    const val PAIR_APART = 38f
}
