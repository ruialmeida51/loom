package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain

// How many charms fit.
val ClimbDomain.places: Int
    get() = StairsTuning.hero(hero).places + count(AlterationDomain.FALSE_WALL) +
        charms.count { it.finish == FinishDomain.SEE_THROUGH }

// How many treats fit in the pocket.
val ClimbDomain.treatPlaces: Int
    get() = StairsTuning.TREAT_PLACES + count(AlterationDomain.DEEP_POCKETS)

// How many cards are held on this stair. There is always one, or nothing could be played.
val ClimbDomain.handSize: Int
    get() {
        val less = if (rule == RuleDomain.SMALLER_HAND) StairsTuning.SMALLER_HAND else 0
        val more = count(AlterationDomain.CARD_TABLE, AlterationDomain.BANQUET_TABLE)
        val whole = StairsTuning.HAND_SIZE + amount(BendDomain.MORE_CARDS) + more + cardsMore
        return (whole - less - cardsLost).coerceAtLeast(1)
    }

// How many hands and swaps there are at the start of a stair, whatever its rule.
internal val ClimbDomain.handsAStair: Int
    get() {
        val more = count(AlterationDomain.HANDRAIL, AlterationDomain.SECOND_HANDRAIL)
        val whole = StairsTuning.hero(hero).hands + amount(BendDomain.MORE_HANDS) + more
        return (whole - count(AlterationDomain.BASEMENT)).coerceAtLeast(1)
    }

internal val ClimbDomain.swapsAStair: Int
    get() {
        val more = count(AlterationDomain.LAUNDRY_CHUTE, AlterationDomain.DUMB_WAITER)
        val less = count(AlterationDomain.CELLAR) +
            if (trouble >= TroubleDomain.TIRED) 1 else 0
        val whole = StairsTuning.hero(hero).swaps + amount(BendDomain.MORE_SWAPS) + more
        return (whole - less).coerceAtLeast(0)
    }

// The most buttons that what is saved can bring in.
internal val ClimbDomain.mostInterest: Int
    get() = when {
        has(AlterationDomain.WALL_SAFE) -> StairsTuning.INTEREST_WITH_SAFE
        has(AlterationDomain.SAVINGS_JAR) -> StairsTuning.INTEREST_WITH_JAR
        else -> StairsTuning.MOST_INTEREST
    }

internal fun ClimbDomain.count(vararg which: AlterationDomain): Int = which.count { has(it) }
