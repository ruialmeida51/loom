package com.eyther.lumbridge.features.savings.domain.model

import kotlinx.datetime.LocalDate

/** Money somebody put aside, or took back out when [amountMinor] is negative. */
data class SavingsEntryDomain(
    val id: String,
    val goalId: String,
    val memberId: String,
    val amountMinor: Long,
    val note: String,
    val happenedOn: LocalDate,
) {
    companion object {
        const val MAX_NOTE_LENGTH = 120
    }
}
