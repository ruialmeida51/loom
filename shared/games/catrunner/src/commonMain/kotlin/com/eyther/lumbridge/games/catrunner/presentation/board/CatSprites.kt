package com.eyther.lumbridge.games.catrunner.presentation.board

import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain

internal const val CAT_SPRITES = "files/sprites/cat.txt"

internal val LootDomain.spriteName: String get() = "loot_${name.lowercase()}"
