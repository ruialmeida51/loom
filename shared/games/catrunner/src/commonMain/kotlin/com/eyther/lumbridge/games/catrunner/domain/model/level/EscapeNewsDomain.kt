package com.eyther.lumbridge.games.catrunner.domain.model.level

private const val FELT_FROM = 60f

/** What just happened in a level, for the board to show. */
sealed interface EscapeNewsDomain {
    data object Leapt : EscapeNewsDomain
    data object Grabbed : EscapeNewsDomain
    data object Jumped : EscapeNewsDomain
    data object Dashed : EscapeNewsDomain
    data object Slid : EscapeNewsDomain
    data object SlamBegan : EscapeNewsDomain
    data object Climbed : EscapeNewsDomain

    /** @param speed it came down with. */
    data class Landed(val speed: Float, val slammed: Boolean) : EscapeNewsDomain {
        // Hard enough to be seen and heard.
        val isFelt: Boolean get() = slammed || speed > FELT_FROM
    }

    data class WentThrough(val planks: StandDomain) : EscapeNewsDomain
    data class ThrownUp(val awning: StandDomain, val slammed: Boolean) : EscapeNewsDomain
    data class FishCaught(val thing: LevelThingDomain) : EscapeNewsDomain
    data class SecretFound(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PowerTaken(val thing: LevelThingDomain) : EscapeNewsDomain
    data class Smashed(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PigeonLandedOn(val thing: LevelThingDomain) : EscapeNewsDomain
    data class PigeonLeft(val thing: LevelThingDomain) : EscapeNewsDomain
    data class LanternLit(val x: Float) : EscapeNewsDomain

    /** @param thing null for a wall. */
    data class BubbleBurst(val thing: LevelThingDomain?) : EscapeNewsDomain
    data class Bumped(val thing: LevelThingDomain?) : EscapeNewsDomain
    data object Caught : EscapeNewsDomain
    data object Fell : EscapeNewsDomain
    data object StartedAgain : EscapeNewsDomain
    data object JumpedHome : EscapeNewsDomain
    data object CameHome : EscapeNewsDomain
}
