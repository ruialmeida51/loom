package com.eyther.lumbridge.features.notes.domain.model

import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import kotlin.time.Instant

/**
 * One thing somebody at home did, as anyone at home could already see on the other tabs.
 *
 * @param targetId Who was paid, for a payment.
 * @param amount Negative when money was taken out of savings.
 * @param count How many items a shopping line stands for; [subject] names the first.
 */
data class HouseActivityDomain(
    val kind: HouseActivityKindDomain,
    val actorId: String,
    val targetId: String?,
    val subject: String,
    val amount: MoneyDomain?,
    val count: Int,
    val happenedAt: Instant,
)
