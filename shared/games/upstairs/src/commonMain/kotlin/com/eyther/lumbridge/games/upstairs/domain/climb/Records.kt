package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountedHandDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain

/** How far along [unlock] is, from 0 to 1. */
fun StairsRecordDomain.progress(unlock: UnlockDomain): Float =
    (done(unlock.goal).toFloat() / unlock.amount).coerceIn(0f, 1f)

/** Unlocks whatever is due. */
internal fun StairsRecordDomain.withUnlocks(): StairsRecordDomain =
    copy(unlocked = unlocked + UnlockDomain.entries.filter { done(it.goal) >= it.amount })

internal fun StairsRecordDomain.plus(goal: GoalDomain, amount: Int = 1): StairsRecordDomain =
    copy(goals = goals + (goal to done(goal) + amount))

internal fun StairsRecordDomain.after(counted: CountedHandDomain): StairsRecordDomain {
    val holds = counted.hand.holds
    val kind = counted.hand.kind
    val goals = buildList {
        add(GoalDomain.HANDS)
        if (HandKindDomain.STRAIGHT in holds) add(GoalDomain.STRAIGHTS)
        if (HandKindDomain.FLUSH in holds) add(GoalDomain.FLUSHES)
        if (HandKindDomain.FOUR_ALIKE in holds) add(GoalDomain.FOURS_ALIKE)
        if (kind == HandKindDomain.FULL_HOUSE) add(GoalDomain.FULL_HOUSES)
        if (kind.secret) add(GoalDomain.SECRET_HANDS)
    }
    return goals.fold(this) { record, goal -> record.plus(goal) }
        .atLeast(goal = GoalDomain.DIGITS_IN_ONE_HAND, amount = counted.score.toString().length)
        .copy(
            bestHand = maxOf(bestHand, counted.score),
            secrets = if (kind.secret) secrets + kind else secrets,
        )
}

/** Remembers that [climb] got to the top. */
internal fun StairsRecordDomain.won(climb: ClimbDomain): StairsRecordDomain {
    val before = tops[climb.hero]
    val most = if (before == null) climb.trouble else maxOf(before, climb.trouble)
    return plus(GoalDomain.CLIMBS_WON).copy(tops = tops + (climb.hero to most))
}

/** Remembers how far [climb] has got. */
internal fun StairsRecordDomain.reached(climb: ClimbDomain): StairsRecordDomain {
    val day = climb.day
    val today = daily
    val before = if (today != null && today.day == day) today.stairs else 0
    return atLeast(goal = GoalDomain.STAIRS_IN_ONE_CLIMB, amount = climb.climbed).copy(
        best = maxOf(best, climb.climbed),
        daily = if (day == null) {
            daily
        } else {
            DailyClimbDomain(day = day, stairs = maxOf(before, climb.climbed))
        },
    )
}

private fun StairsRecordDomain.atLeast(goal: GoalDomain, amount: Int) =
    copy(goals = goals + (goal to maxOf(done(goal), amount)))
