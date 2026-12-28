package com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockHelperDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockTrickDomain

/** A short message over the pile. [turn] picks between ways of saying the same thing. */
sealed interface SockNotice {
    data object HowTo : SockNotice
    data class MoreWashing(val turn: Int) : SockNotice
    data class ToTheChair(val turn: Int) : SockNotice
    data class Named(val kind: SockKindDomain) : SockNotice
    data class RareFound(val rare: RareSockDomain) : SockNotice

    data class NewTrick(val trick: SockTrickDomain) : SockNotice

    data class HelperFound(val helper: SockHelperDomain) : SockNotice
    data object NothingStarted : SockNotice
    data object CatLeft : SockNotice
    data class CatPoked(val turn: Int, val foldsLeft: Int) : SockNotice
}
