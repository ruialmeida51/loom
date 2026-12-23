package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain

/**
 * @param painting Null while the picture is being read.
 * @param number The colour in hand. Null once every piece is coloured.
 * @param finished The last piece has settled, so the picture can be admired.
 * @param round Goes up when the picture starts again from empty.
 */
data class PaintingState(
    val painting: PaintingDomain? = null,
    val number: Int? = null,
    val finished: Boolean = false,
    val round: Int = 0,
    val confirmingStartOver: Boolean = false,
) {
    // The hardest piece of this colour to find, for whoever is stuck.
    val hiddenPiece: Int? = number?.let { painting?.smallestOpen(colour = it) }
}
