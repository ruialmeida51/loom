package com.eyther.lumbridge.games.sockmatch.domain.model

/** What just happened, for the board to show and the ViewModel to pass on. */
sealed interface SockNewsDomain {
    data object Loaded : SockNewsDomain

    /**
     * @param gold one of them was gold.
     * @param neat it took no more than three socks.
     * @param emptied nothing is left on the line or the chair.
     */
    data class Folded(
        val socks: List<SockDomain>,
        val points: Int,
        val gold: Boolean,
        val neat: Boolean,
        val emptied: Boolean,
    ) : SockNewsDomain

    data class Named(val kind: SockKindDomain) : SockNewsDomain
    data class HelperFound(val helper: SockHelperDomain) : SockNewsDomain
    data class CatLeft(val cat: SleepingCatDomain) : SockNewsDomain
    data class RareFound(val sock: SockDomain, val rare: RareSockDomain) : SockNewsDomain

    data object Thawed : SockNewsDomain

    data object LineFell : SockNewsDomain

    data object Chaired : SockNewsDomain
    data object Tumbled : SockNewsDomain
}
