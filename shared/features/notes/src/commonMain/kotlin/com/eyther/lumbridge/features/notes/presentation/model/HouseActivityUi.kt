package com.eyther.lumbridge.features.notes.presentation.model

import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import kotlinx.datetime.LocalDate

/** One line of news. [actor] is null for someone who has since left the home. */
data class HouseActivityUi(
    val activity: HouseActivityDomain,
    val actor: MemberDomain?,
    val target: MemberDomain?,
    val actorIsUser: Boolean,
    val targetIsUser: Boolean,
    val happenedOn: LocalDate,
    val today: LocalDate,
    val time: String,
)
