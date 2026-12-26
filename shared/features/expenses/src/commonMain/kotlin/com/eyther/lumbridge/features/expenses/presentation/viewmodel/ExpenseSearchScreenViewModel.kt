package com.eyther.lumbridge.features.expenses.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountPeopleUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SearchLedgerUseCase
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "ExpenseSearchScreenViewModel"
private const val TYPING_PAUSE_MILLIS = 300L
private const val MAX_QUERY_LENGTH = 80 // Each letter can grow tenfold in the address sent.

/** Searches one account's whole ledger as its reader types, one search at a time. */
class ExpenseSearchScreenViewModel(
    private val params: ExpenseSearchScreenViewModelContract.Params,
    private val getAccountPeopleUseCase: GetAccountPeopleUseCase,
    private val searchLedgerUseCase: SearchLedgerUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : ExpenseSearchScreenViewModelContract() {
    private data class Matches(
        val accountPeople: AccountPeopleDomain,
        val page: LedgerPageDomain,
    )

    private val inputState = MutableStateFlow("")
    private var readerWord: String = ""
    private val mutableState = MutableStateFlow(
        ExpenseSearchState(
            userId = context.userId,
            timeZone = context.timeZone,
            today = today(context.timeZone),
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { query ->
                copy(
                    query = query,
                )
            }
        }
    override val state = mutableState.asStateFlow()

    // The search on its way. A newer one cancels it, so a late answer never replaces it.
    private var searchJob: Job? = null

    override fun onQueryChanged(query: String, readerWord: String) {
        logManager.debug(TAG, "📝 onQueryChanged()")

        val typed = query.take(MAX_QUERY_LENGTH)
        val asksTheSame = typed.trim() == inputState.value.trim()
        inputState.value = typed
        this.readerWord = readerWord
        if (asksTheSame) return

        searchJob?.cancel()
        if (typed.isBlank()) {
            mutableState.update { oldState ->
                oldState.withoutOutcome().copy(
                    found = null,
                    searching = false,
                )
            }
            return
        }
        startSearching()
        searchJob = launch {
            delay(TYPING_PAUSE_MILLIS)
            showMatches(result = search(), keepsMatches = false)
        }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (inputState.value.isBlank() || state.value.searching) return
        searchJob?.cancel()
        mutableState.update { oldState ->
            oldState.withoutOutcome().copy(
                searching = true,
                refreshing = true,
            )
        }
        searchJob = launch {
            val result = delayAtLeast { search(size = sizeOnShow(), rereadsPeople = true) }
            showMatches(result = result, keepsMatches = true)
        }
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        if (state.value.found?.records.isNullOrEmpty() || state.value.searching) return
        searchJob?.cancel()
        startSearching()
        searchJob = launch {
            showMatches(result = search(size = sizeOnShow()), keepsMatches = true)
        }
    }

    override fun onLoadMore() {
        logManager.debug(TAG, "📝 onLoadMore()")

        if (state.value.pagination.canLoadMore) loadMore()
    }

    override fun onRetryLoadMore() {
        logManager.debug(TAG, "📝 onRetryLoadMore()")

        if (state.value.loadMoreError != null) loadMore()
    }

    private fun loadMore() {
        val cursor = state.value.found?.nextCursor ?: return
        mutableState.update { oldState ->
            oldState.copy(
                loadingMore = true,
                loadMoreError = null,
            )
        }
        searchJob = launch {
            val result = search(after = cursor)
            mutableState.update { oldState -> oldState.withOlder(result = result) }
        }
    }

    private fun startSearching() {
        mutableState.update { oldState ->
            oldState.withoutOutcome().copy(
                searching = true,
            )
        }
    }

    /** Enough for a search from the newest record to bring back as many as there were. */
    private fun sizeOnShow(): Int =
        maxOf(LedgerPageDomain.PAGE_SIZE, state.value.found?.records.orEmpty().size)

    /** @param keepsMatches The query is the same, so its matches stay if this failed. */
    private fun showMatches(result: AppResult<Matches>, keepsMatches: Boolean) {
        val day = today(context.timeZone)
        mutableState.update { oldState ->
            oldState
                .withMatches(result = result, keepsMatches = keepsMatches)
                .copy(
                    today = day,
                )
        }
    }

    private suspend fun search(
        after: LedgerCursorDomain? = null,
        size: Int = LedgerPageDomain.PAGE_SIZE,
        rereadsPeople: Boolean = false,
    ): AppResult<Matches> = safeCall {
        val knownPeople = if (rereadsPeople) null else state.value.accountPeople
        val accountPeople = knownPeople
            ?: getAccountPeopleUseCase(accountId = params.accountId).getOrThrow()
        val page = searchLedgerUseCase(
            text = inputState.value,
            readerWord = readerWord,
            accountPeople = accountPeople,
            after = after,
            size = size,
        )

        Matches(accountPeople = accountPeople, page = page.getOrThrow())
    }

    /** Clears what the previous search left behind, except its matches. */
    private fun ExpenseSearchState.withoutOutcome(): ExpenseSearchState =
        copy(
            refreshing = false,
            loadingMore = false,
            loadMoreError = null,
            error = null,
        )

    private fun ExpenseSearchState.withMatches(
        result: AppResult<Matches>,
        keepsMatches: Boolean,
    ): ExpenseSearchState {
        val answered = copy(
            searching = false,
            refreshing = false,
        )

        return when (result) {
            is AppResult.Success ->
                answered.copy(
                    accountPeople = result.value.accountPeople,
                    found = result.value.page,
                )
            is AppResult.Failure ->
                answered.copy(
                    found = if (keepsMatches) found else null,
                    error = result.error.toExpensesTextResource(),
                )
        }
    }

    private fun ExpenseSearchState.withOlder(result: AppResult<Matches>): ExpenseSearchState =
        when (result) {
            is AppResult.Success ->
                copy(
                    found = found?.append(older = result.value.page),
                    loadingMore = false,
                )
            is AppResult.Failure ->
                copy(
                    loadingMore = false,
                    loadMoreError = result.error.toExpensesTextResource(),
                )
        }
}
