package com.eyther.lumbridge.games.upstairs.domain.model

/** @param needsHand what is inside is used on cards, so some are dealt for it. */
enum class ParcelKindDomain(val needsHand: Boolean = false) {
    CARDS,
    TREATS(needsHand = true),
    LESSONS,
    CHARMS,
    GHOSTS(needsHand = true),
}
