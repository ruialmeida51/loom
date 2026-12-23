package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

/**
 * One person in the house and where they stand with you on the everyday account.
 *
 * @param amount What is owed one way or the other; null when nothing is.
 */
@Immutable
data class HousePersonUi(
    val member: MemberDomain,
    val isCurrentUser: Boolean,
    val status: HousePersonStatusUi,
    val amount: String?,
)
