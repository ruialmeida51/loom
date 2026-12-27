package com.eyther.lumbridge.games.duststorm.domain.model

/**
 * How something in the dark behaves. What it looks like is its [StormCompanyDomain]. A runner goes
 * straight across the room and is gone. A wall comes with others, in a ring that closes slowly.
 */
enum class StormKindDomain { SLOW, QUICK, HEAVY, ZIGZAG, RUNNER, WALL }
