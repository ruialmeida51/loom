package com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain

/** A short message over the cupboard. */
sealed interface TidyNotice {
    data object HowTo : TidyNotice
    data class Found(val find: FindDomain) : TidyNotice

    /** @param turn picks between ways of saying it. */
    data class BramHelped(val turn: Int) : TidyNotice
}
