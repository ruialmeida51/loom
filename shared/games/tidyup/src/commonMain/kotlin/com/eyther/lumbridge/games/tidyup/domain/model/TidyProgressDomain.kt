package com.eyther.lumbridge.games.tidyup.domain.model

import com.eyther.lumbridge.games.tidyup.domain.TidyTuning

/**
 * What one person has tidied.
 *
 * @param thingsPutRight everything in every finished cupboard.
 * @param wallLength cupboards finished one after another on the long wall.
 * @param cupboard the one left half done. The long wall waits separately in [wallCupboard].
 */
data class TidyProgressDomain(
    val nextCupboard: Int = 1,
    val thingsPutRight: Int = 0,
    val wallLength: Int = 0,
    val finds: Set<FindDomain> = emptySet(),
    val cupboard: CupboardDomain? = null,
    val wallCupboard: CupboardDomain? = null,
) {
    val wallOpen: Boolean get() = nextCupboard > TidyTuning.WALL_OPENS_AFTER
}
