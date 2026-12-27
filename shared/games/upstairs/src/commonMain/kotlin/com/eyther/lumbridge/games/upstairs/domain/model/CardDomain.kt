package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * One card of the deck of this climb.
 *
 * @param id tells two of the same card apart.
 * @param learned points it has picked up for good.
 */
data class CardDomain(
    val id: Int,
    val rank: RankDomain,
    val suit: SuitDomain,
    val trim: TrimDomain? = null,
    val finish: FinishDomain? = null,
    val wax: WaxDomain? = null,
    val learned: Int = 0,
)
