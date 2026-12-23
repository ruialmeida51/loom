package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate

/**
 * @param plan What is being planned, or null while its sheet is closed.
 * @param book The meals to choose from in that sheet.
 */
data class DinnerHostState(
    val userId: String,
    val today: LocalDate,
    val plan: DinnerPlanUi? = null,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val people: ImmutableList<MemberDomain> = persistentListOf(),
    val busy: Boolean = false,
    val planError: TextResource? = null,
    val feedback: TextResource? = null,
)
