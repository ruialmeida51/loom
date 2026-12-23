package com.eyther.lumbridge.features.savings.domain.model

import kotlinx.datetime.LocalDate

/** What a person puts aside on the 1st of every month, until they stop or the goal is reached. */
data class SavingsScheduleDomain(
    val goalId: String,
    val memberId: String,
    val amountMinor: Long,
    val nextOn: LocalDate,
)
