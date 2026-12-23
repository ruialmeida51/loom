package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.runtime.Immutable

/** What the board writes, already in the player's language. */
@Immutable
internal data class SockShouts(
    val neat: String,
    val clear: String,
    val hint: String,
    val streak: String,
    val multiplier: String,
)
