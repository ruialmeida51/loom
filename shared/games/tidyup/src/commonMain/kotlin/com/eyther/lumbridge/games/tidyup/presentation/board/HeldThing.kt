package com.eyther.lumbridge.games.tidyup.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain

/**
 * A thing under a finger.
 *
 * @param from where the finger went down.
 * @param shelf the one it would land on, at [place], once it has [moved].
 */
internal data class HeldThing(
    val thing: StoodThingDomain,
    val from: Offset,
    val at: Offset,
    val shelf: Int,
    val place: Int,
    val moved: Boolean = false,
)
