package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import kotlinx.datetime.LocalDate

/**
 * @param loading the save has not been read yet.
 * @param saved the climb to carry on with from the menu.
 * @param climb the one on screen. Null on the menu, and behind by a hand while one is counted.
 * @param picked ids of the cards that are lifted out of the hand.
 * @param glance what the picked cards would make. Null when there are none.
 * @param suggested ids of cards that go well together, for somebody's first hand.
 * @param counting null when no hand is being counted.
 * @param unlocked what this climb made the house give up.
 * @param todaysHero who climbs today's stairs.
 */
data class StairsState(
    val loading: Boolean = true,
    val record: StairsRecordDomain = StairsRecordDomain(),
    val saved: ClimbDomain? = null,
    val climb: ClimbDomain? = null,
    val picked: Set<Int> = emptySet(),
    val glance: HandGlanceDomain? = null,
    val suggested: Set<Int> = emptySet(),
    val counting: CountingGlance? = null,
    val unlocked: List<UnlockDomain> = emptyList(),
    val today: LocalDate? = null,
    val todaysHero: HeroDomain? = null,
)
