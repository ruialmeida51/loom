package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class PaintingScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<PaintingState>

    abstract fun onNumberSelected(number: Int)

    abstract fun onPiecePainted(piece: Int)

    abstract fun onStartOver()

    abstract fun onStartOverCancelled()

    abstract fun onStartOverConfirmed()

    /** Finds what to colour next and hands its id over. */
    abstract fun onNextPicture(onFound: (pictureId: String) -> Unit)

    data class Params(val pictureId: String)
}
