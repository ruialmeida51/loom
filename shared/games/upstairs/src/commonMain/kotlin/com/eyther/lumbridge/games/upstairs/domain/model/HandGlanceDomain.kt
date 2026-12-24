package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * What picked cards would make, before any charm.
 *
 * @param kind null while one of the cards is face down.
 * @param refused the rule that would make it worth nothing.
 */
data class HandGlanceDomain(
    val kind: HandKindDomain?,
    val counted: Set<Int> = emptySet(),
    val points: WholeNumber = WholeNumber.Zero,
    val multiplier: WholeNumber = WholeNumber.Zero,
    val refused: RuleDomain? = null,
)
