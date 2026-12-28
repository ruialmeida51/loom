package com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import kotlinx.coroutines.flow.StateFlow

abstract class ButtonBoxHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<ButtonBoxState>

    /** Carries on where the drawer or the bottomless box was left, or opens it. */
    abstract fun onBoardOpened(bottomless: Boolean)

    /** Somebody is back at the box, so the drawer they finished is put away. */
    abstract fun onBoxShown()

    abstract fun onSameDrawer()

    abstract fun onNextDrawer()

    /** Opens the drawer that ran out of swaps again, laid out anew. */
    abstract fun onTryAgain()

    /** Plays [move] out and says what the board has to show. */
    abstract fun play(move: BoxMoveDomain): List<BoxStep>

    /**
     * The board has come as far as [round].
     *
     * @param resting nothing more is waiting to be shown.
     */
    abstract fun show(round: BoxRoundDomain, resting: Boolean)
}
