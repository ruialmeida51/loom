package com.eyther.lumbridge.games.common.domain.model

/** @param best what it counts is up to the game: points, seconds, waves. Higher is better. */
data class GameScoreDomain(val game: GameDomain, val userId: String, val best: Int)
