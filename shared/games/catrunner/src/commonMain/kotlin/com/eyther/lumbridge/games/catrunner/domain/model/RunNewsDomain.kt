package com.eyther.lumbridge.games.catrunner.domain.model

/** What just happened, for the board to show. */
sealed interface RunNewsDomain {
    data object JumpedAgain : RunNewsDomain
    data object Landed : RunNewsDomain
    data object Bounced : RunNewsDomain

    /** @param worth how many it counts as. More than one is golden. */
    data class FishCaught(val x: Float, val y: Float, val worth: Int) : RunNewsDomain

    /** @param loot null when it was an obstacle, which only a dash breaks. */
    data class Smashed(val x: Float, val y: Float, val loot: LootDomain?) : RunNewsDomain
    data class PigeonLandedOn(val x: Float, val y: Float) : RunNewsDomain
    data class PigeonLeft(val x: Float, val y: Float) : RunNewsDomain
    data class CloseShave(val x: Float, val y: Float) : RunNewsDomain
    data class Hurt(val fell: Boolean) : RunNewsDomain
    data object ShieldBurst : RunNewsDomain
    data class PowerTaken(val power: PowerDomain) : RunNewsDomain
    data class ComboEnded(val count: Int) : RunNewsDomain

    /** @param index how many came before it. */
    data class ChaseBegan(val index: Int) : RunNewsDomain

    /** @param pay in fish, twice as many when it was [clean]. */
    data class GotAway(val index: Int, val pay: Int, val clean: Boolean) :
        RunNewsDomain
    data class MissionDone(val mission: MissionDomain) : RunNewsDomain
}
