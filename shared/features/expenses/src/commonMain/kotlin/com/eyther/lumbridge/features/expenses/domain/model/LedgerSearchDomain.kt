package com.eyther.lumbridge.features.expenses.domain.model

/**
 * What an account's records are searched for. Any one of the matches is enough.
 *
 * @param title Text an expense's name contains, ignoring case and accents.
 * @param peopleIds Who paid for an expense, or gave or received a repayment.
 */
data class LedgerSearchDomain(val title: String, val peopleIds: Set<String>) {

    fun matches(record: LedgerRecordDomain): Boolean =
        when (record) {
            is LedgerRecordDomain.Purchase ->
                record.expense.title.toSearchText().contains(title.toSearchText()) ||
                    record.expense.paidBy in peopleIds
            is LedgerRecordDomain.Repayment ->
                record.settlement.from in peopleIds || record.settlement.to in peopleIds
        }
}
