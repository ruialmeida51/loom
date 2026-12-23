package com.eyther.lumbridge.games.buttonbox.domain.model

/** What a finger can do. */
sealed interface BoxMoveDomain {
    data class Swap(val from: BoxCellDomain, val to: BoxCellDomain) : BoxMoveDomain
    data class Use(val at: BoxCellDomain) : BoxMoveDomain
}
