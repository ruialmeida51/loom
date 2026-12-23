package com.eyther.lumbridge.games.upstairs.domain.model

/** Where a climb is: on the stairs, or in the room behind a door. */
sealed interface StairsPageDomain {
    data object Doors : StairsPageDomain

    data object Fight : StairsPageDomain

    data class Reward(
        val cards: List<CardDomain>,
        val buttons: Int,
        val hardestHit: Int,
        val boss: Boolean,
    ) : StairsPageDomain

    data class Find(val keepsakes: List<KeepsakeDomain>) : StairsPageDomain

    data class Odd(val room: OddRoomDomain) : StairsPageDomain

    /** @param heals how much life a cup gives back. */
    data class Tea(val heals: Int) : StairsPageDomain

    data object Workbench : StairsPageDomain

    data class SwapTable(val items: List<StallItemDomain>) : StairsPageDomain

    /** @param from the room to go back to without choosing. */
    data class Sharpen(val from: StairsPageDomain) : StairsPageDomain

    /** @param from the room to go back to without choosing. */
    data class LoseCard(val from: StairsPageDomain) : StairsPageDomain

    data object TopOfTheStairs : StairsPageDomain

    data object Over : StairsPageDomain
}
