package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * A hand from the first card to the score.
 *
 * @param cards what was played, counted or not.
 * @param charms as they are after it.
 * @param broken ids of the cards that did not survive it.
 * @param learned ids of the cards that got better, and by how much.
 * @param trimmed ids of the cards that were trimmed, and how.
 * @param practised how often this kind of hand was practised by it.
 */
data class CountedHandDomain(
    val hand: HandDomain,
    val cards: List<CardDomain>,
    val steps: List<CountStepDomain>,
    val score: WholeNumber,
    val charms: List<OwnedCharmDomain>,
    val buttons: Int,
    val broken: Set<Int>,
    val learned: Map<Int, Int>,
    val trimmed: Map<Int, TrimDomain>,
    val practised: Int,
)
