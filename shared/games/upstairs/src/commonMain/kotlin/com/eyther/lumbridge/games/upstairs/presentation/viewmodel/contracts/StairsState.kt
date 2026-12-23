package com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts

import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import kotlinx.datetime.LocalDate

/**
 * @param loading the save has not been read yet.
 * @param saved the climb to carry on with from the menu.
 * @param climb the one on screen. Null on the menu.
 * @param unlocked what this climb made the house give up.
 * @param glance null when nobody is fighting.
 */
data class StairsState(
    val loading: Boolean = true,
    val record: StairsRecordDomain = StairsRecordDomain(),
    val saved: ClimbDomain? = null,
    val climb: ClimbDomain? = null,
    val page: StairsPageDomain = StairsPageDomain.Doors,
    val unlocked: List<UnlockDomain> = emptyList(),
    val glance: FightGlance? = null,
    val today: LocalDate? = null,
)
