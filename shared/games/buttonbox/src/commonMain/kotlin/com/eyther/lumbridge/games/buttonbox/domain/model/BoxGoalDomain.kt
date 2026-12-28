package com.eyther.lumbridge.games.buttonbox.domain.model

/** What a drawer asks for. */
sealed interface BoxGoalDomain {
    val count: Int

    data class Collect(val kind: ButtonKindDomain, override val count: Int) : BoxGoalDomain
    data class Unpick(override val count: Int) : BoxGoalDomain
    data class Untie(override val count: Int) : BoxGoalDomain
    data class OpenTins(override val count: Int) : BoxGoalDomain
    data class BringDown(override val count: Int) : BoxGoalDomain
    data class CatchMoths(override val count: Int) : BoxGoalDomain
    data class Beat(val boss: BoxBossDomain, override val count: Int) : BoxGoalDomain
}
