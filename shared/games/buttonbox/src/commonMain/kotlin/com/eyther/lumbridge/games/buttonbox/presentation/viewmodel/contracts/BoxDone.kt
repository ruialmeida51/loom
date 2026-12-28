package com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain

/**
 * @param keepsake what lay at the back of the drawer, if anything did.
 * @param restored what the shop got back for it, if it still missed something.
 */
data class BoxDone(
    val drawer: Int,
    val spools: Int,
    val swaps: Int,
    val keepsake: KeepsakeDomain?,
    val restored: ShopPieceDomain?,
)
