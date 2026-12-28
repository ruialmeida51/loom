package com.eyther.lumbridge.games.catrunner.domain.model.level

import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain

/**
 * @param index where it is among the things of the level.
 * @param height of what it stands on, or of its middle for what hangs in the air.
 * @param loot what it is, for something to knock off.
 */
data class LevelThingDomain(
    val index: Int,
    val kind: ThingKindDomain,
    val x: Float,
    val height: Float,
    val loot: LootDomain? = null,
)
