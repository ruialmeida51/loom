package com.eyther.lumbridge.games.buttonbox.data.local.model

import kotlinx.serialization.Serializable

@Serializable
internal data class SavedBox(
    val drawer: Int = 1,
    val spools: Map<Int, Int> = emptyMap(),
    val best: Int = 0,
    val round: SavedRound? = null,
    val bottomless: SavedRound? = null,
)
