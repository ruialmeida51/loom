package com.eyther.lumbridge.features.household.presentation.model

import com.eyther.lumbridge.core.presentation.resources.TextResource

/** @param dismiss What keeping things as they are is called, when Cancel could mean the action. */
data class HouseholdConfirmationContentUi(
    val title: TextResource,
    val message: TextResource,
    val action: TextResource,
    val destructive: Boolean,
    val dismiss: TextResource? = null,
    val balanceMemberId: String? = null,
    val requiresName: Boolean = false,
)
