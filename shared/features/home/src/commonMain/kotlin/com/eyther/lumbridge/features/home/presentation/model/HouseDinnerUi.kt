package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain

/**
 * Tonight at a glance.
 *
 * @param kind Null when nothing is planned.
 * @param meal The name of the planned meal.
 */
@Immutable
data class HouseDinnerUi(val kind: DinnerKindDomain?, val meal: String)
