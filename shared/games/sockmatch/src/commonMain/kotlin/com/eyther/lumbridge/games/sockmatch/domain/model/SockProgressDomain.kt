package com.eyther.lumbridge.games.sockmatch.domain.model

import com.eyther.lumbridge.games.sockmatch.domain.SockTuning

/**
 * What one person has done in the launderette.
 *
 * @param mostFolds the best endless pile, in sets.
 * @param drawer how many sets of each kind were folded, ever.
 * @param rares the odd ones found.
 * @param wash the one left half done. The endless pile waits separately in [endlessWash].
 */
data class SockProgressDomain(
    val nextWash: Int = 1,
    val buttons: Int = 0,
    val mostFolds: Int = 0,
    val drawer: Map<SockKindDomain, Int> = emptyMap(),
    val things: Set<LaunderetteThingDomain> = emptySet(),
    val rares: Set<RareSockDomain> = emptySet(),
    val wash: WashDomain? = null,
    val endlessWash: WashDomain? = null,
) {
    val endlessOpen: Boolean get() = nextWash > SockTuning.ENDLESS_OPENS_AFTER


    fun isNamed(kind: SockKindDomain): Boolean =
        (drawer[kind] ?: 0) >= SockTuning.FOLDS_FOR_A_NAME
}
