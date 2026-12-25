package com.eyther.lumbridge.features.expenses.domain.model

data class ExpenseSplitSelectionDomain(
    val method: ExpenseSplitMethodDomain,
    val participants: Set<String>,
    val values: Map<String, Long> = emptyMap(),
) {
    /** The same split without anybody who isn't among [memberIds]. */
    fun among(memberIds: Set<String>): ExpenseSplitSelectionDomain {
        val left = participants.filter { it in memberIds }.toSet()
        return if (left.size == participants.size) this
        else copy(participants = left, values = values.filterKeys { it in left })
    }

    companion object {
        /** Everyone alike. */
        fun equal(memberIds: Set<String>): ExpenseSplitSelectionDomain =
            ExpenseSplitSelectionDomain(
                method = ExpenseSplitMethodDomain.EQUAL,
                participants = memberIds,
            )
    }
}
