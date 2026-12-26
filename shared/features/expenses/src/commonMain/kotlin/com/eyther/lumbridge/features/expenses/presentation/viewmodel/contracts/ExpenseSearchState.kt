package com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.components.pagination.PaginationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.presentation.mapper.toHistoryDays
import com.eyther.lumbridge.features.expenses.presentation.mapper.toHistoryItem
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/**
 * @param accountPeople Whose names can be searched, once they are loaded.
 * @param found The matches loaded so far; null until a search has answered.
 * @param searching A search or a reload of its matches is on its way.
 * @param error The search failed; matches it already had are still in [found].
 */
data class ExpenseSearchState(
    val userId: String,
    val timeZone: String,
    val today: LocalDate,
    val query: String = "",
    val accountPeople: AccountPeopleDomain? = null,
    val found: LedgerPageDomain? = null,
    val searching: Boolean = false,
    val refreshing: Boolean = false,
    val loadingMore: Boolean = false,
    val loadMoreError: TextResource? = null,
    val error: TextResource? = null,
) {
    private val memberNames: Map<String, String> = accountPeople?.people
        .orEmpty()
        .associate { it.id to it.name }

    // The matches as the ledger shows them; the last ones stay while a changed query is searched.
    val days: ImmutableList<HistoryDayUi> = found?.records
        .orEmpty()
        .map { record ->
            record.toHistoryItem(
                memberNames = memberNames,
                userId = userId,
                currency = accountPeople?.account?.currency ?: "EUR",
                timeZone = timeZone,
            )
        }
        .toHistoryDays()
    val showsPrompt: Boolean = query.isBlank()
    val showsLoading: Boolean = !showsPrompt && searching && days.isEmpty()
    val showsNothingFound: Boolean = !showsPrompt && !searching && found != null && days.isEmpty()
    val pagination: PaginationUi = PaginationUi(
        hasMore = found?.nextCursor != null,
        loadingMore = loadingMore,
        loadMoreError = loadMoreError,
        enabled = !searching && error == null,
    )
}
