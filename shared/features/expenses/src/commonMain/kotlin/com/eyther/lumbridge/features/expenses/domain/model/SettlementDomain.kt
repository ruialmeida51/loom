package com.eyther.lumbridge.features.expenses.domain.model

import kotlinx.datetime.LocalDate

/**
 * @param createdAt ISO-8601 instant the record was entered; empty until the server stores it.
 */
data class SettlementDomain(
    val id: String,
    val from: String,
    val to: String,
    val amountMinor: Long,
    val occurredOn: LocalDate,
    val accountId: String = "",
    val createdBy: String = "",
    val version: Long = 0,
    val createdAt: String = "",
) {
    fun canManage(userId: String, isOwner: Boolean): Boolean =
        isOwner || userId == createdBy || userId == from || userId == to
}
