package com.eyther.lumbridge.games.buttonbox.data.local.model

import kotlinx.serialization.Serializable

/**
 * A piece is a word: a button's kind with its knot or moth after a slash, a tool, a key, a tin
 * with its lids, or a boss with the part of it that lies here.
 *
 * @param edition of the drawers it was opened from. Their layouts change between editions.
 */
@Serializable
internal data class SavedRound(
    val edition: Int = 1,
    val drawer: Int? = null,
    val pieces: List<String> = emptyList(),
    val patches: List<Int> = emptyList(),
    val left: List<Int> = emptyList(),
    val luck: Int = 0,
    val swaps: Int = 0,
    val points: Int = 0,
    val buttons: Int = 0,
)
