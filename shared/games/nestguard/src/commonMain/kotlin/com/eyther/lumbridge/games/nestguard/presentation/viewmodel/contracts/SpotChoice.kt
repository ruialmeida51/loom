package com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.model.BuiltDomain

/** What can be done with the spot that was tapped. */
@Stable
sealed interface SpotChoice {
    val spot: Int
    val at: BoardSpot

    data class Build(
        override val spot: Int,
        override val at: BoardSpot,
        val offers: List<BuildOffer>,
    ) : SpotChoice

    /** @param levelPrice null at the very top. */
    data class Improve(
        override val spot: Int,
        override val at: BoardSpot,
        val built: BuiltDomain,
        val levelPrice: Int?,
        val affordable: Boolean,
        val worth: Int,
    ) : SpotChoice

    data class PickWay(
        override val spot: Int,
        override val at: BoardSpot,
        val built: BuiltDomain,
        val offers: List<WayOffer>,
        val worth: Int,
    ) : SpotChoice
}
