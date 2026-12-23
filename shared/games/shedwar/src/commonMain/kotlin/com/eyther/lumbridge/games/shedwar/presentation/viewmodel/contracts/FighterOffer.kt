package com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain

/**
 * @param waiting how many of them have been paid for and are not out yet.
 * @param trainedPart from 0 to 1, how nearly the next one is out. 0 while others go first.
 */
data class FighterOffer(
    val fighter: FighterDomain,
    val cost: Int,
    val affordable: Boolean,
    val waiting: Int,
    val trainedPart: Float,
)
