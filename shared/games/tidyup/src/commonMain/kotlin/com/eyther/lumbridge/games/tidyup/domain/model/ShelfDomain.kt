package com.eyther.lumbridge.games.tidyup.domain.model

data class ShelfDomain(val kind: ThingDomain, val things: List<StoodThingDomain>) {
    val idea: IdeaDomain get() = kind.idea

    // Only what is on it now. The cupboard knows whether something is missing.
    val inOrder: Boolean
        get() = when (idea) {
            IdeaDomain.FACING -> things.distinctBy(StoodThingDomain::flipped).size == 1
            IdeaDomain.STRAIGHT -> things.all { it.tilt == 0f }
            IdeaDomain.COLOUR, IdeaDomain.HEIGHT, IdeaDomain.FULLNESS, IdeaDomain.SIZE,
            IdeaDomain.BURNT -> {
                val ranks = things.map(StoodThingDomain::rank)
                ranks == ranks.sorted() || ranks == ranks.sortedDescending()
            }
        }
}
