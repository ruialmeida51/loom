package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * The fishmonger is right behind.
 *
 * @param index how many chases came before it.
 * @param mistakes not one of them pays double.
 */
data class ChaseDomain(val index: Int, val mistakes: Int = 0)
