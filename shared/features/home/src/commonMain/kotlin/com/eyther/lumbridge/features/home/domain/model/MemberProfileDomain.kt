package com.eyther.lumbridge.features.home.domain.model

import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.expenses.domain.model.SuggestedSettlementDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain

/**
 * One housemate as the household sees them: who they are, how they like to be paid, where they
 * stand on the everyday account (the one Home shows) and the tasks waiting on them.
 * [handles] is null when they share no payment details, or when [handlesError] says why they could
 * not be read.
 *
 * @param handlesError Null once their payment details were read.
 * @param members Everyone in the household, to name the other side of each repayment.
 */
data class MemberProfileDomain(
    val member: MemberDomain,
    val members: List<MemberDomain>,
    val handles: PaymentHandlesDomain?,
    val balances: Map<String, Long>,
    val tasks: List<TaskDomain>,
    val handlesError: AppError? = null,
) {
    // The repayments that would settle the everyday account and involve this member.
    val settlements: List<SuggestedSettlementDomain> = safeCall {
        HouseholdLedgerDomain.suggestions(balances)
    }
        .getOrNull()
        .orEmpty()
        .filter { it.from == member.id || it.to == member.id }

    // Their open tasks, soonest first and undated ones last.
    val openTasks: List<TaskDomain> = tasks
        .filter { !it.completed && it.assigneeId == member.id }
        .sortedWith(
            compareBy<TaskDomain> { it.dueAt == null }.thenBy { it.dueAt }.thenBy { it.id },
        )

    /** Keeps the payment details that [before] had when these could not be read again. */
    fun keepingHandlesOf(before: MemberProfileDomain?): MemberProfileDomain =
        if (handlesError == null || before == null || before.member.id != member.id) {
            this
        } else {
            copy(handles = before.handles, handlesError = before.handlesError)
        }
}
