package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * How a climb with one hero differs from the others.
 *
 * @param places how many charms fit.
 * @param faces whether there are any jacks, queens and kings in the deck.
 * @param suits whose cards are in the deck, over and over until it is full.
 * @param isFair points and multiplier are split evenly before they meet, and the stairs ask for
 *   more.
 * @param treats in the pocket from the start.
 * @param alterations how many are there from the start.
 */
data class HeroRulesDomain(
    val hands: Int = 4,
    val swaps: Int = 3,
    val places: Int = 5,
    val buttons: Int = 4,
    val faces: Boolean = true,
    val suits: List<SuitDomain> = SuitDomain.entries,
    val isFair: Boolean = false,
    val treats: List<TreatDomain> = emptyList(),
    val alterations: Int = 0,
)
