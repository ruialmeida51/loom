package com.eyther.lumbridge.features.expenses.domain.model

import com.eyther.lumbridge.core.domain.errors.AppError

/**
 * The Money overview of one account: the loaded part of its history and everyone's balance,
 * which the server adds up over the whole history rather than over the loaded pages.
 *
 * @param loadingMore An older page is on its way.
 * @param loadMoreError The last older page failed to load; the pages already loaded are still
 *   [history].
 */
data class AccountLedgerDomain(
    val account: ExpenseAccountDomain,
    val history: LedgerPageDomain,
    val balances: Map<String, Long>,
    val loadingMore: Boolean = false,
    val loadMoreError: AppError? = null,
)
