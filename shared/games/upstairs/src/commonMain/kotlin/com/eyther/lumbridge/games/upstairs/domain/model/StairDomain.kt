package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * One stair as it lies ahead.
 *
 * @param number from 1 up.
 * @param rule null on an ordinary stair.
 * @param target the score that beats it.
 * @param pay buttons for beating it.
 */
data class StairDomain(
    val number: Int,
    val guard: GuardDomain,
    val rule: RuleDomain?,
    val target: WholeNumber,
    val pay: Int,
) {
    val isBig: Boolean get() = rule != null
}
