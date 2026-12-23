package com.eyther.lumbridge.games.shedwar.domain.model

import com.eyther.lumbridge.games.shedwar.domain.ShedTuning

/**
 * How far along the street the feud has spread, and what you had when the last neighbour gave up.
 *
 * @param number of the neighbour who is next. The first one is 1.
 * @param turrets the age of each turret on the shelf.
 * @param lifePart how much of your shed is still standing, from 0 to 1.
 */
data class StreetDomain(
    val number: Int = 1,
    val age: AgeDomain = AgeDomain.STONE,
    val coins: Int = ShedTuning.FIRST_COINS,
    val experience: Int = 0,
    val turrets: List<AgeDomain> = emptyList(),
    val places: Int = 1,
    val lifePart: Float = 1f,
)
