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

    // Whatever is being read. A newer request cancels it, so a late answer never replaces it.
    private var readJob: Job? = null

    override fun onQueryChanged(query: String, readerWord: String) {
        logManager.debug(TAG, "📝 onQueryChanged()")

        val typed = query.take(MAX_QUERY_LENGTH)
        val asksTheSame = typed.trim() == inputState.value.trim()
        inputState.value = typed
        this.readerWord = readerWord
        if (asksTheSame) return

        readJob?.cancel()
        if (typed.isBlank()) {
            mutableState.update { oldState -> oldState.withoutSearch() }
            return
        }
        mutableState.update { oldState -> oldState.whileReading() }
        readJob = launch {
            delay(TYPING_PAUSE_MILLIS)
            read(keepsMatches = false)
        }
    }

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (inputState.value.isBlank() || state.value.reading) return
        readJob?.cancel()
        mutableState.update { oldState ->
            oldState.whileReading().copy(
                accountPeople = null,
                refreshing = true,
            )
        }
        readJob = launch { read(keepsMatches = true, minimumMillis = 300L) }
    }

    override fun onContentChanged() {
        logManager.debug(TAG, "📝 onContentChanged()")

        if (state.value.found?.records.isNullOrEmpty() || state.value.reading) return
        readJob?.cancel()
        mutableState.update { oldState -> oldState.whileReading() }
        readJob = launch { read(keepsMatches = true) }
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
        readJob = launch {
            val result = search(after = cursor)
            mutableState.update { oldState -> oldState.withOlder(result = result) }
        }
    }

    /**
     * Searches from the newest record again.
     *
     * @param keepsMatches The query is the same, so its matches stay if this fails and come back
     *   as many as they were.
     */
    private suspend fun read(keepsMatches: Boolean, minimumMillis: Long = 0L) {
        val shown = if (keepsMatches) state.value.found?.records.orEmpty().size else 0
        val result = delayAtLeast(timeToWaitInMillis = minimumMillis) {
            search(size = maxOf(LedgerPageDomain.PAGE_SIZE, shown))
        }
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
    ): AppResult<Matches> = safeCall {
        val accountPeople = state.value.accountPeople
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

    private fun ExpenseSearchState.whileReading(): ExpenseSearchState =
        copy(
            reading = true,
            refreshing = false,
            loadingMore = false,
            loadMoreError = null,
            error = null,
        )

    private fun ExpenseSearchState.withoutSearch(): ExpenseSearchState =
        whileReading().copy(
            found = null,
            reading = false,
        )

    private fun ExpenseSearchState.withMatches(
        result: AppResult<Matches>,
        keepsMatches: Boolean,
    ): ExpenseSearchState {
        val read = copy(
            reading = false,
            refreshing = false,
        )

        return when (result) {
            is AppResult.Success ->
                read.copy(
                    accountPeople = result.value.accountPeople,
                    found = result.value.page,
                )
            is AppResult.Failure ->
                read.copy(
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
