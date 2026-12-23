package com.eyther.lumbridge.games.nestguard.domain.model

/** Something worth telling the player in words. */
sealed interface NestNewsDomain {
    data class HeroJoined(val hero: HeroDomain) : NestNewsDomain
    data class GearFound(val gear: GearDomain) : NestNewsDomain
    data class LandingReached(val floor: Int, val landing: LandingDomain) : NestNewsDomain
    data class WaveLost(val wave: Int) : NestNewsDomain
    data class FloorLost(val floor: Int) : NestNewsDomain
}
