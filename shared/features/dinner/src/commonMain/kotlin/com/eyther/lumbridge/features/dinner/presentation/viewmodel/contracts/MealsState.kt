package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import kotlinx.datetime.LocalDate

data class MealsState(
    val today: LocalDate,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val loadError: TextResource? = null,
)
