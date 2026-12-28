package com.eyther.lumbridge.games.catrunner.domain.model

/**
 * How a level went.
 *
 * @param paid what the fish came to in the end.
 * @param clean nothing went wrong on the way.
 * @param isBest nobody ever brought more home from it, and it was not the first time.
 */
data class EscapeOutcomeDomain(
    val level: Int,
    val loot: LootDomain,
    val paid: Int,
    val secrets: Int,
    val secretsOf: Int,
    val clean: Boolean,
    val isBest: Boolean,
)
