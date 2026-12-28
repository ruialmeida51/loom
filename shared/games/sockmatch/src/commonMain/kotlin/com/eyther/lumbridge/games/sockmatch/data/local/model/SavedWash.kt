package com.eyther.lumbridge.games.sockmatch.data.local.model

import kotlinx.serialization.Serializable

/** @param edition of the rules it was started with. */
@Serializable
internal data class SavedWash(
    val edition: Int = 1,
    val number: Int = 1,
    val endless: Boolean = false,
    val seed: Int = 0,
    val pile: List<SavedSock> = emptyList(),
    val line: List<SavedSock> = emptyList(),
    val chair: List<SavedSock> = emptyList(),
    val nextId: Int = 0,
    val loads: Int = 0,
    val cat: SavedCat? = null,
    val helpers: Map<String, Int> = emptyMap(),
    val folds: Int = 0,
    val streak: Int = 0,
    val sinceFold: Int = 0,
    val points: Int = 0,
    val buttons: Int = 0,
    val fullLines: Int = 0,
    val taken: Int = 0,
    val rare: String? = null,
)
