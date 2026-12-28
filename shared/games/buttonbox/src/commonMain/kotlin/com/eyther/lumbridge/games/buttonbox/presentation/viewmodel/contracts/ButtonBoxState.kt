package com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain

/**
 * What the pages show around the board.
 *
 * @param save null until it has been read.
 * @param round the board as it is seen now, which runs a little behind the move being played.
 * @param deal goes up when another board is laid out.
 * @param ranOut the swaps ran out before the drawer was tidy.
 * @param done the drawer that has just been finished.
 */
data class ButtonBoxState(
    val save: BoxSaveDomain? = null,
    val round: BoxRoundDomain? = null,
    val deal: Int = 0,
    val ranOut: Boolean = false,
    val done: BoxDone? = null,
)
