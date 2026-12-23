package com.eyther.lumbridge.games.nestguard.domain.model

/** The one thing worth doing next. */
sealed interface GoalDomain {
    val part: Float

    data class PickHelper(val climbing: Boolean) : GoalDomain {
        override val part: Float = 1f
    }

    data class TryOn(val gear: GearDomain, val hero: HeroDomain) : GoalDomain {
        override val part: Float = 1f
    }

    data class LearnTrick(val hero: HeroDomain) : GoalDomain {
        override val part: Float = 1f
    }

    data class ReachLevel(
        val hero: HeroDomain,
        val level: Int,
        override val part: Float,
    ) : GoalDomain

    data class BeatBoss(val boss: BossDomain, override val part: Float) : GoalDomain

    data class ReachFloor(
        val floor: Int,
        val best: Int,
        override val part: Float,
    ) : GoalDomain

    data class NewBestFloor(override val part: Float) : GoalDomain
}
