package com.eyther.lumbridge.features.expenses.domain

import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource.Companion.expense
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource.Companion.settlement
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerSearchDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.SearchLedgerUseCase
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class LedgerSearchTest {
    private val source = LedgerFixtureDataSource()
    private val searchLedger = SearchLedgerUseCase(expenseDataSource = source)
    private val account = LedgerFixtureDataSource.account.copy(
        guests = listOf(ExpenseGuestDomain(id = "marta", name = "Marta", version = 1)),
    )
    private val accountPeople = AccountPeopleDomain(
        account = account,
        people = account.withGuests(
            members = listOf(
                MemberDomain(id = "you", name = "Martim", role = "owner"),
                MemberDomain(id = "alex", name = "Alex", role = "member"),
            ),
        ),
    )

    @Test
    fun aNameFindsMembersAndGuestsWhateverItsCase() = runTest {
        searchLedger(text = "  MART ", accountPeople = accountPeople)
        searchLedger(text = "pizza", accountPeople = accountPeople)
        assertEquals(
            listOf(
                LedgerSearchDomain(title = "MART", peopleIds = setOf("you", "marta")),
                LedgerSearchDomain(title = "pizza", peopleIds = emptySet()),
            ),
            source.searches,
        )
    }

    @Test
    fun anExpenseMatchesByNameOrPayerAndAPaymentByWhoWasInIt() = runTest {
        source.expenses = listOf(
            expense(id = "Alexandria tickets", secondsAgo = 1),
            expense(id = "Milk", secondsAgo = 2).copy(paidBy = "alex"),
            expense(id = "Bread", secondsAgo = 3),
        )
        source.settlements = listOf(
            settlement(id = "from-alex", secondsAgo = 4),
            settlement(id = "to-alex", secondsAgo = 5).copy(from = "you", to = "alex"),
            settlement(id = "others", secondsAgo = 6).copy(from = "you", to = "marta"),
        )
        val found = searchLedger(text = "alex", accountPeople = accountPeople).getOrThrow()
        assertEquals(
            listOf("Alexandria tickets", "Milk", "from-alex", "to-alex"),
            found.records.map { it.id },
        )
    }

    @Test
    fun matchesComeAPageAtATimeAndAReloadKeepsAsManyAsWereShown() = runTest {
        source.expenses = (1..320).map { expense(id = "Bill $it", secondsAgo = it) }
        val first = searchLedger(text = "bill", accountPeople = accountPeople).getOrThrow()
        assertEquals(50, first.records.size)
        val second = searchLedger(
            text = "bill",
            accountPeople = accountPeople,
            after = assertNotNull(first.nextCursor),
        )
            .getOrThrow()
        assertEquals("Bill 51", second.records.first().id)
        source.pageReads.clear()
        val reloaded = searchLedger(text = "bill", accountPeople = accountPeople, size = 320)
            .getOrThrow()
        assertEquals(source.expenses.map { it.id }, reloaded.records.map { it.id })
        assertNull(reloaded.nextCursor)
        assertEquals(listOf(200, 120), source.pageReads.map { it.second })
    }
}
