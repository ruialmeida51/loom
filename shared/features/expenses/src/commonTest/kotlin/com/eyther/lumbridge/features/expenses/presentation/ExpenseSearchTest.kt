package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource.Companion.expense
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountPeopleUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SearchLedgerUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseSearchScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseSearchTest {

    @Test
    fun typingSearchesOnceItPauses() = searching { ledger, viewModel ->
        assertTrue(viewModel.state.value.showsPrompt)
        for (typed in listOf("p", "pi", "piz", "pizza")) {
            viewModel.type(typed)
            advanceTimeBy(100)
        }
        assertTrue(viewModel.state.value.showsLoading)
        assertTrue(ledger.searches.isEmpty())
        settle()
        assertEquals(listOf("pizza"), ledger.searches.map { it.title })
        assertEquals(listOf("Pizza night"), viewModel.shown())
        assertFalse(viewModel.state.value.showsLoading)
    }

    @Test
    fun aSlowAnswerNeverReplacesANewerOne() = searching { ledger, viewModel ->
        val slow = CompletableDeferred<Unit>()
        ledger.searchGate = slow
        viewModel.type("pizza")
        settle()
        ledger.searchGate = null
        viewModel.type("bread")
        settle()
        slow.complete(Unit)
        settle()
        assertEquals(listOf("pizza", "bread"), ledger.searches.map { it.title })
        assertEquals(listOf("Bread"), viewModel.shown())
    }

    @Test
    fun aSpaceAfterAWordDoesNotSearchAgain() = searching { ledger, viewModel ->
        viewModel.type("pizza")
        settle()
        viewModel.type("pizza ")
        settle()
        assertEquals("pizza ", viewModel.state.value.query)
        assertEquals(1, ledger.searches.size)
        assertEquals(listOf("Pizza night"), viewModel.shown())
    }

    @Test
    fun clearingTheTextForgetsTheMatchesAndTheSearchOnItsWay() = searching { ledger, viewModel ->
        viewModel.type("pizza")
        settle()
        viewModel.type("bread")
        viewModel.type("")
        settle()
        assertTrue(viewModel.state.value.showsPrompt)
        assertFalse(viewModel.state.value.searching)
        assertTrue(viewModel.shown().isEmpty())
        assertEquals(1, ledger.searches.size)
    }

    @Test
    fun nothingFoundIsSaidOnlyOnceTheServerAnswers() = searching { _, viewModel ->
        viewModel.type("sushi")
        runCurrent()
        assertFalse(viewModel.state.value.showsNothingFound)
        settle()
        assertTrue(viewModel.state.value.showsNothingFound)
    }

    @Test
    fun aFailedSearchCanBeTriedAgain() = searching { ledger, viewModel ->
        ledger.pageFailure = CommonError.NoConnection()
        viewModel.type("pizza")
        settle()
        assertNotNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.showsNothingFound)
        ledger.pageFailure = null
        viewModel.onRefresh()
        settle()
        assertNull(viewModel.state.value.error)
        assertEquals(listOf("Pizza night"), viewModel.shown())
    }

    @Test
    fun typingDuringAPullUncoversTheSearch() = searching { _, viewModel ->
        viewModel.type("pizza")
        settle()
        viewModel.onRefresh()
        runCurrent()
        viewModel.type("bread")
        assertFalse(viewModel.state.value.refreshing)
        assertEquals(listOf("Pizza night"), viewModel.shown())
        settle()
        assertEquals(listOf("Bread"), viewModel.shown())
    }

    @Test
    fun aFailedPullKeepsWhoIsWho() = searching { ledger, viewModel ->
        viewModel.type("pizza")
        settle()
        ledger.pageFailure = CommonError.NoConnection()
        viewModel.onRefresh()
        settle()
        assertNotNull(viewModel.state.value.error)
        assertNotNull(viewModel.state.value.accountPeople)
    }

    @Test
    fun aFailureDropsTheMatchesOfAnotherWordAndKeepsThoseOfTheSame() =
        searching { ledger, viewModel ->
            viewModel.type("pizza")
            settle()
            ledger.pageFailure = CommonError.NoConnection()
            viewModel.onRefresh()
            settle()
            assertNotNull(viewModel.state.value.error)
            assertEquals(listOf("Pizza night"), viewModel.shown())
            viewModel.type("bread")
            settle()
            assertNotNull(viewModel.state.value.error)
            assertTrue(viewModel.shown().isEmpty())
        }

    @Test
    fun comingBackFromAnEditedOrDeletedExpenseShowsWhatIsLeft() = searching { ledger, viewModel ->
        ledger.expenses = (1..80).map { expense(id = "Bill $it", secondsAgo = it) }
        viewModel.type("bill")
        settle()
        viewModel.onLoadMore()
        settle()
        assertEquals(80, viewModel.shown().size)
        ledger.expenses = ledger.expenses.drop(1)
        viewModel.onContentChanged()
        assertFalse(viewModel.state.value.showsLoading)
        settle()
        assertEquals("bill", viewModel.state.value.query)
        assertEquals(ledger.expenses.map { it.title }, viewModel.shown())
    }

    @Test
    fun olderMatchesLoadAndAFailedPageCanBeTriedAgain() = searching { ledger, viewModel ->
        ledger.expenses = (1..80).map { expense(id = "Bill $it", secondsAgo = it) }
        viewModel.type("bill")
        settle()
        assertEquals(50, viewModel.shown().size)
        ledger.pageFailure = CommonError.NoConnection()
        viewModel.onLoadMore()
        settle()
        assertNotNull(viewModel.state.value.loadMoreError)
        assertEquals(50, viewModel.shown().size)
        ledger.pageFailure = null
        viewModel.onRetryLoadMore()
        settle()
        assertEquals(ledger.expenses.map { it.title }, viewModel.shown())
        assertFalse(viewModel.state.value.pagination.hasMore)
    }

    @Test
    fun anotherWordDropsTheOlderPageOnItsWay() = searching { ledger, viewModel ->
        ledger.expenses = (1..80).map { expense(id = "Bill $it", secondsAgo = it) } +
            expense(id = "Bread", secondsAgo = 90)
        viewModel.type("bill")
        settle()
        val slow = CompletableDeferred<Unit>()
        ledger.searchGate = slow
        viewModel.onLoadMore()
        settle()
        ledger.searchGate = null
        viewModel.type("bread")
        settle()
        slow.complete(Unit)
        settle()
        assertEquals(listOf("Bread"), viewModel.shown())
        assertFalse(viewModel.state.value.loadingMore)
    }

    @Test
    fun theWordForTheReaderFollowsTheLanguageOnShow() = searching { ledger, viewModel ->
        viewModel.onQueryChanged(query = "tu", readerWord = "Tu")
        settle()
        viewModel.onQueryChanged(query = "tu ", readerWord = "You")
        viewModel.onQueryChanged(query = "tua", readerWord = "You")
        settle()
        assertEquals(listOf(setOf("you"), emptySet()), ledger.searches.map { it.peopleIds })
    }

    private fun ExpenseSearchScreenViewModel.type(query: String) =
        onQueryChanged(query = query, readerWord = "You")

    private fun ExpenseSearchScreenViewModel.shown(): List<String> =
        state.value.found?.expenses.orEmpty().map { it.title }

    private fun TestScope.settle() {
        advanceTimeBy(350)
        runCurrent()
    }

    private fun searching(
        block: suspend TestScope.(LedgerFixtureDataSource, ExpenseSearchScreenViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val references = ExpenseFormFixture().apply {
            accountResult.complete(AppResult.Success(account))
            membersResult.complete(AppResult.Success(members))
        }
        val ledger = LedgerFixtureDataSource().apply {
            expenses = listOf(
                expense(id = "Pizza night", secondsAgo = 1),
                expense(id = "Bread", secondsAgo = 2),
            )
        }
        val viewModel = ExpenseSearchScreenViewModel(
            params = ExpenseSearchScreenViewModelContract.Params(accountId = "home"),
            getAccountPeopleUseCase = GetAccountPeopleUseCase(
                expenseAccountDataSource = references.accounts,
                householdDataSource = references.household,
                context = references.context,
            ),
            searchLedgerUseCase = SearchLedgerUseCase(
                expenseDataSource = ledger,
                context = references.context,
            ),
            context = references.context,
            logManager = LogManager(),
        )
        try {
            backgroundScope.launch { viewModel.state.collect {} }
            runCurrent()
            block(ledger, viewModel)
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
