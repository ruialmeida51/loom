package com.eyther.lumbridge.games.tidyup.presentation.board

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain

/** What the board writes, already in the player's language. */
@Immutable
internal data class TidyShouts(
    val ideas: Map<IdeaDomain, String>,
    val tidy: List<String>,
    val chain: String,
    val before: String,
    val after: String,
)
