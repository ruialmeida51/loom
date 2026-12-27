package com.eyther.lumbridge.games.upstairs.domain.model

sealed interface StairsPageDomain {
    /** The stair ahead, to be climbed or sneaked past. */
    data object Choosing : StairsPageDomain

    data object Playing : StairsPageDomain

    data class Paid(val pay: PayDomain) : StairsPageDomain

    data class Shop(val shop: ShopDomain) : StairsPageDomain

    /**
     * An open parcel.
     *
     * @param left how many of [items] can still be kept.
     * @param back where it goes on afterwards.
     */
    data class Parcel(
        val parcel: ParcelDomain,
        val items: List<ParcelItemDomain>,
        val left: Int,
        val back: StairsPageDomain,
    ) : StairsPageDomain

    /** All eight floors are climbed. */
    data object TopOfTheStairs : StairsPageDomain

    data object Over : StairsPageDomain
}
