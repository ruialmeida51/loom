package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain

internal const val CAT_SPRITES = "files/sprites/cat.txt"

internal val LootDomain.spriteName: String get() = "loot_${name.lowercase()}"

internal val PowerDomain.spriteName: String get() = "power_${name.lowercase()}"

/** Each district has its own things in the way. Pigeons and crates are the same all over. */
internal fun ObstacleKindDomain.spriteIn(district: DistrictDomain): String = when (this) {
    ObstacleKindDomain.PIGEON -> "pigeon_flying"
    ObstacleKindDomain.WASHING -> "washing_sheet"
    ObstacleKindDomain.THROWN -> "thrown"
    ObstacleKindDomain.BLOCK, ObstacleKindDomain.POLE, ObstacleKindDomain.LOW ->
        "${district.name.lowercase()}_${name.lowercase()}"
}
