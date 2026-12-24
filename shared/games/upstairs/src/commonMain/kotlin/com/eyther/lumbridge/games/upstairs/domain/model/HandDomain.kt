package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What some cards make together.
 *
 * @param counted those that are part of it, in the order they were played.
 * @param holds every simple kind inside it: a full house also holds a pair.
 */
data class HandDomain(
    val kind: HandKindDomain,
    val counted: List<CardDomain>,
    val holds: Set<HandKindDomain>,
)
