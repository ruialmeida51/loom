package com.eyther.lumbridge.features.expenses.domain.model

import kotlinx.datetime.LocalDate

/**
 * @param createdAt ISO-8601 instant the record was entered; empty until the server stores it.
 * @param original Set when the expense was paid in another currency; [amountMinor] is then its
 *   conversion.
 */
data class ExpenseDomain(
    val id: String,
    val title: String,
    val amountMinor: Long,
    val paidBy: String,
    val category: ExpenseCategoryDomain,
    val occurredOn: LocalDate,
    val shares: Map<String, Long>,
    val recurring: Boolean = false,
    val accountId: String = "",
    val version: Long = 0,
    val createdBy: String = "",
    val splitMethod: ExpenseSplitMethodDomain = ExpenseSplitMethodDomain.AMOUNTS,
    val splitValues: Map<String, Long> = emptyMap(),
    val createdAt: String = "",
    val original: OriginalAmountDomain? = null,
    val hasReceipt: Boolean = false,
) {
    fun canManage(userId: String, isOwner: Boolean): Boolean =
        userId == createdBy || userId == paidBy || isOwner

    /** What this expense means for [userId]; the payer lent whatever was not their own share. */
    fun standing(userId: String): ExpenseStandingDomain {
        val ownShare = shares[userId] ?: 0L
        val lent = amountMinor - ownShare
        return when {
            userId == paidBy && lent > 0 -> ExpenseStandingDomain.Lent(amountMinor = lent)
            userId == paidBy -> ExpenseStandingDomain.OnlyTheirs
            ownShare > 0 -> ExpenseStandingDomain.Owes(amountMinor = ownShare)
            else -> ExpenseStandingDomain.NotInvolved
        }
    }
}
