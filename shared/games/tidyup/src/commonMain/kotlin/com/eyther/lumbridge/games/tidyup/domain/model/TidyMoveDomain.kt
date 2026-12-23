package com.eyther.lumbridge.games.tidyup.domain.model

/** Something a player can do. */
sealed interface TidyMoveDomain {
    val thing: Int

    /** Stands a thing on [shelf], before whatever is at [place] now. */
    data class Stand(override val thing: Int, val shelf: Int, val place: Int) : TidyMoveDomain

    /** Turns it round, or hangs it straight. */
    data class Turn(override val thing: Int) : TidyMoveDomain
}
