package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * How a climb with one hero differs from the others.
 *
 * @param places how many charms fit.
 * @param faces whether there are any jacks, queens and kings in the deck.
 */
data class HeroRulesDomain(
    val hands: Int,
    val swaps: Int,
    val places: Int,
    val buttons: Int,
    val faces: Boolean = true,
)
