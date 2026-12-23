package com.eyther.lumbridge.games.tidyup.domain.model

/** What just happened, for the board to show and the ViewModel to pass on. */
sealed interface TidyNewsDomain {
    /** @param shelf where it happened. */
    data class PutRight(val shelf: Int, val points: Int, val chain: Int) : TidyNewsDomain
    data class ShelfTidy(val shelf: Int) : TidyNewsDomain
    data class Found(val find: FindDomain, val first: Boolean) : TidyNewsDomain
}
