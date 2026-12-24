package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface StairsPageDomain {
    data object Playing : StairsPageDomain

    data class Paid(val pay: PayDomain) : StairsPageDomain

    data class Shop(val shop: ShopDomain) : StairsPageDomain

    /** All eight floors are climbed. */
    data object TopOfTheStairs : StairsPageDomain

    data object Over : StairsPageDomain
}
