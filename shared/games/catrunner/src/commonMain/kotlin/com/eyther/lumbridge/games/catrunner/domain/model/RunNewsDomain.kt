package com.eyther.lumbridge.games.catrunner.domain.model

/** What just happened, for the board to show. */
sealed interface RunNewsDomain {
    data object JumpedAgain : RunNewsDomain
    data object Landed : RunNewsDomain
    data class FishCaught(val x: Float, val y: Float) : RunNewsDomain

    /** @param loot null when it was an obstacle, which only catnip breaks. */
    data class Smashed(val x: Float, val y: Float, val loot: LootDomain?) : RunNewsDomain
    data class PigeonLandedOn(val x: Float, val y: Float) : RunNewsDomain
    data class CloseShave(val x: Float, val y: Float) : RunNewsDomain
    data class Hurt(val fell: Boolean) : RunNewsDomain
    data object UmbrellaOpened : RunNewsDomain
    data class PowerTaken(val power: PowerDomain) : RunNewsDomain
    data class ComboEnded(val count: Int) : RunNewsDomain
    data class MissionDone(val mission: MissionDomain) : RunNewsDomain
}
