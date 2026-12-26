package com.eyther.lumbridge.features.expenses.presentation.viewmodel.draft

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain

/** Who a form holds: the one who pays and those who share. */
internal data class PayingDraft(val paidBy: String, val split: ExpenseSplitSelectionDomain) {
    /**
     * Without anybody who left the account while the form was away. [initial], what the form would
     * show, takes over where nobody is left; whoever it names stays, as an older record may.
     */
    fun among(memberIds: Set<String>, initial: PayingDraft): PayingDraft {
        val allowed = memberIds + initial.split.participants
        val left = split.among(memberIds = allowed)
        return PayingDraft(
            paidBy = if (paidBy in allowed) paidBy else initial.paidBy,
            split = if (left.participants.isEmpty()) initial.split else left,
        )
    }
}
