package com.eyther.lumbridge.games.nestguard.domain

import com.eyther.lumbridge.games.nestguard.domain.model.FoeKindDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LandingDomain

/** Every number that makes the game easier or harder, in one place. */
internal object NestTuning {
    const val WAVES = 10
    const val LIVES = 10
    const val FLOORS_PER_LANDING = 10
    const val FLOORS_PER_LAYOUT = 5
    const val FLOORS_PER_HELPER = 3
    const val SPRING_CLEAN_LEVEL = 3

    // Levels that open a pair of tricks.
    val TRICK_LEVELS = listOf(3, 6, 10)

    // Each level hits harder and costs more. Costs grow faster, which is what slows things down.
    const val DAMAGE_PER_LEVEL = 1.3
    const val COST_PER_LEVEL = 1.38
    const val BUTTONS_PER_STAGE = 1.17
    const val BUTTONS_PER_WAVE = 4
    const val IDLE_PER_MINUTE = 0.45

    // Dust gets tougher in three steps, one for each room, and then by the floor.
    const val TOUGHER_KITCHEN = 1.25
    const val TOUGHER_LIVING_ROOM = 1.33
    const val TOUGHER_ATTIC = 1.36
    const val TOUGHER_FLOOR = 1.165
    const val FIRST_FLOOR = 0.5
    const val FLOOR_BOSS = 0.75
    const val TOUGHER_SPRING_CLEAN = 0.55
    const val STRONGER_SPRING_CLEAN = 0.4

    // The stairs hurry you: a little with every floor, and more once a floor drags on.
    const val HASTE_PER_FLOOR = 0.012f
    const val HASTE_FLOORS = 60
    const val PATIENCE_SECONDS = 32f
    const val IMPATIENCE = 0.05f

    // The Duke breathes in and out once in this many seconds.
    const val SNORE_SECONDS = 20f

    // A big move goes off by itself after this long. Tapping first makes it stronger.
    const val BIG_MOVE_WAIT = 2.5f
    const val TAPPED_MOVE = 1.5f

    fun hero(hero: HeroDomain): HeroTuning = when (hero) {
        HeroDomain.PIP -> HeroTuning(
            damage = 7.0,
            pause = 1.2f,
            reach = 112f,
            cost = 12.0,
            charge = 24f,
        )
        HeroDomain.MOSS -> HeroTuning(
            damage = 5.5,
            pause = 0.45f,
            reach = 132f,
            cost = 10.0,
            charge = 20f,
        )
        HeroDomain.WICK -> HeroTuning(
            damage = 3.0,
            pause = 0.75f,
            reach = 118f,
            cost = 14.0,
            charge = 26f,
        )
        HeroDomain.BRAM -> HeroTuning(
            damage = 13.0,
            pause = 1.35f,
            reach = 92f,
            cost = 18.0,
            charge = 24f,
        )
    }

    fun foe(kind: FoeKindDomain): FoeTuning = when (kind) {
        FoeKindDomain.BUNNY -> FoeTuning(health = 15.0, speed = 34f, buttons = 1.0)
        FoeKindDomain.SOCK -> FoeTuning(health = 11.0, speed = 56f, buttons = 1.0)
        FoeKindDomain.CLUMP -> FoeTuning(health = 42.0, speed = 24f, buttons = 2.4)
        FoeKindDomain.BOSS -> FoeTuning(health = 330.0, speed = 15f, buttons = 26.0)
    }

    fun landing(landing: LandingDomain): LandingTuning = when (landing) {
        LandingDomain.COATS -> LandingTuning(reach = 0.85f)
        LandingDomain.WET -> LandingTuning(pace = 1.2f, buttons = 1.5)
        LandingDomain.LAMPS -> LandingTuning(quickness = 1.25f)
        LandingDomain.HEAVY -> LandingTuning(crowd = 0.5f, health = 2.0)
        LandingDomain.BEDROOM -> LandingTuning(charge = 2f)
        LandingDomain.CROWD -> LandingTuning(crowd = 1.7f, health = 0.6)
        LandingDomain.ECHO -> LandingTuning(echo = true)
    }

    data class HeroTuning(
        val damage: Double,
        val pause: Float,
        val reach: Float,
        val cost: Double,
        val charge: Float,
    )

    data class FoeTuning(val health: Double, val speed: Float, val buttons: Double)

    /** @param echo every tenth hit counts four times. */
    data class LandingTuning(
        val reach: Float = 1f,
        val pace: Float = 1f,
        val quickness: Float = 1f,
        val charge: Float = 1f,
        val buttons: Double = 1.0,
        val crowd: Float = 1f,
        val health: Double = 1.0,
        val echo: Boolean = false,
    )
}
