package com.eyther.lumbridge.games.shedwar.domain

/**
 * How good a neighbour is at this.
 *
 * @param pay how many coins they get for every one you get.
 * @param thinks seconds between two decisions.
 * @param care from 0, sends whoever is cheap, to 1, sends whoever is needed.
 */
internal data class PlanTuning(val pay: Float, val thinks: Float, val care: Float)
