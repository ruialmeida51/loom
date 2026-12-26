package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.EmptyNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.pagination.PaginatedLazyColumn
import com.eyther.lumbridge.core.presentation.components.pagination.PaginationUi
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.search_clear
import com.eyther.lumbridge.features.expenses.generated.resources.search_field
import com.eyther.lumbridge.features.expenses.generated.resources.search_nothing
import com.eyther.lumbridge.features.expenses.generated.resources.search_nothing_body
import com.eyther.lumbridge.features.expenses.generated.resources.search_prompt
import com.eyther.lumbridge.features.expenses.generated.resources.search_you
import com.eyther.lumbridge.features.expenses.presentation.components.MoneySnackbar
import com.eyther.lumbridge.features.expenses.presentation.components.historySection
import com.eyther.lumbridge.features.expenses.presentation.model.HistoryDayUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** Finds an old expense or payment in one account; [hostViewModel] says when one was deleted. */
@Composable
fun ExpenseSearchScreen(
    viewModel: ExpenseSearchScreenViewModelContract,
    hostViewModel: BalancesHostViewModelContract,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val readerWord = stringResource(Res.string.search_you)
    val hostState by hostViewModel.state.platformCollectAsStateOnStart()
    val listState = rememberLazyListState()
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        SearchField(
            query = state.query,
            onQueryChanged = { query ->
                viewModel.onQueryChanged(query = query, readerWord = readerWord)
            },
        )
        PullToRefreshContentContainer(
            modifier = Modifier.weight(1f),
            isRefreshing = state.refreshing,
            onRefresh = viewModel::onRefresh,
            snackbarHost = {
                MoneySnackbar(
                    message = hostState.successMessage,
                    canUndo = hostState.undoPayment != null,
                    busy = hostState.busy,
                    onUndo = hostViewModel::onUndoSettle,
                    onDismiss = hostViewModel::onDismissFeedback,
                )
            },
        ) {
            InnerExpenseSearchScreen(
                listState = listState,
                days = state.days,
                today = state.today,
                showsPrompt = state.showsPrompt,
                showsLoading = state.showsLoading,
                showsNothingFound = state.showsNothingFound,
                error = state.error,
                onRetry = viewModel::onRefresh,
                pagination = state.pagination,
                onLoadMore = viewModel::onLoadMore,
                onRetryLoadMore = viewModel::onRetryLoadMore,
                onOpenExpense = onOpenExpense,
                onOpenPayment = onOpenPayment,
            )
        }
    }
}

@Composable
private fun InnerExpenseSearchScreen(
    listState: LazyListState,
    days: ImmutableList<HistoryDayUi>,
    today: LocalDate,
    showsPrompt: Boolean,
    showsLoading: Boolean,
    showsNothingFound: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
    pagination: PaginationUi,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    onOpenExpense: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    PaginatedLazyColumn(
        modifier = Modifier.fillMaxSize().testTag("expense_search_content"),
        listState = listState,
        pagination = pagination,
        onLoadMore = onLoadMore,
        onRetryLoadMore = onRetryLoadMore,
        contentPadding = rootContentPadding(),
    ) {
        error?.let { message ->
            item(key = "error") { RetryNotice(message = message, onRetry = onRetry) }
        }
        if (showsPrompt)
            item(key = "prompt") {
                Text(
                    text = stringResource(Res.string.search_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        if (showsLoading) item(key = "loading") { LoadingCard() }
        if (showsNothingFound)
            item(key = "nothing_found") {
                EmptyNotice(
                    title = stringResource(Res.string.search_nothing),
                    description = stringResource(Res.string.search_nothing_body),
                )
            }
        historySection(
            days = days,
            today = today,
            busy = false,
            onOpen = onOpenExpense,
            onOpenPayment = onOpenPayment,
        )
    }
}

@Composable
private fun SearchField(query: String, onQueryChanged: (query: String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    // Typing starts at once; coming back to results keeps the keyboard away from them.
    LaunchedEffect(Unit) { if (query.isEmpty()) focusRequester.requestFocus() }
    LabelledTextField(
        modifier = Modifier
            .padding(horizontal = LoomSpacing.content)
            .focusRequester(focusRequester)
            .testTag("expense_search_field"),
        label = stringResource(Res.string.search_field),
        value = query,
        onValueChange = onQueryChanged,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            imeAction = ImeAction.Search,
        ),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                HeadingAction(
                    modifier = Modifier.testTag("clear_expense_search"),
                    glyph = Glyph.CLOSE,
                    label = stringResource(Res.string.search_clear),
                    onClick = {
                        onQueryChanged("")
                        focusRequester.requestFocus()
                    },
                )
            }
        },
    )
}
