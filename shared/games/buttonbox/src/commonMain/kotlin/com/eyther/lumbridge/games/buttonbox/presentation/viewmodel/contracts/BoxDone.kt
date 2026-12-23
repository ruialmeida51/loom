package com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain

/** @param keepsake what lay at the back of the drawer, if anything did. */
data class BoxDone(
    val drawer: Int,
    val spools: Int,
    val swaps: Int,
    val keepsake: KeepsakeDomain?,
)
