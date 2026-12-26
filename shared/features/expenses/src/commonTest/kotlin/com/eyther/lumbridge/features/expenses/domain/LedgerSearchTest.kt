package com.eyther.lumbridge.features.expenses.domain

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource.Companion.expense
import com.eyther.lumbridge.features.expenses.data.fixtures.LedgerFixtureDataSource.Companion.settlement
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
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
    private val searchLedger = SearchLedgerUseCase(
        expenseDataSource = source,
        context = ExpenseFormFixture().context,
    )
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
        search(text = "  MART ")
        search(text = "pizza")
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
        val found = search(text = "alex").getOrThrow()
        assertEquals(
            listOf("Alexandria tickets", "Milk", "from-alex", "to-alex"),
            found.records.map { it.id },
        )
    }

    @Test
    fun matchesComeAPageAtATimeAndAReloadKeepsAsManyAsWereShown() = runTest {
        source.expenses = (1..320).map { expense(id = "Bill $it", secondsAgo = it) }
        val first = search(text = "bill").getOrThrow()
        assertEquals(50, first.records.size)
        val second = search(text = "bill", after = assertNotNull(first.nextCursor)).getOrThrow()
        assertEquals("Bill 51", second.records.first().id)
        source.pageReads.clear()
        val reloaded = search(text = "bill", size = 320)
            .getOrThrow()
        assertEquals(source.expenses.map { it.id }, reloaded.records.map { it.id })
        assertNull(reloaded.nextCursor)
        assertEquals(listOf(200, 120), source.pageReads.map { it.second })
    }

    @Test
    fun accentsDoNotMatterEitherWay() = runTest {
        val titles = listOf("Café", "Pão", "ÁGUA", "Conceicao", "Cafe\u0301")
        source.expenses = titles.mapIndexed { index, title ->
            expense(id = title, secondsAgo = index)
        }
        val finds = mapOf(
            "cafe" to listOf("Café", "Cafe\u0301"),
            "CAFÉ" to listOf("Café", "Cafe\u0301"),
            "pao" to listOf("Pão"),
            "agua" to listOf("ÁGUA"),
            "conceição" to listOf("Conceicao"),
        )
        for ((typed, found) in finds) {
            assertEquals(found, search(text = typed).getOrThrow().records.map { it.id }, typed)
        }
        val people = accountPeople.copy(
            people = listOf(
                MemberDomain(id = "accented", name = "João", role = "member"),
                MemberDomain(id = "plain", name = "Conceicao", role = "member"),
            ),
        )
        assertEquals(setOf("accented"), people.idsNamed(text = "joao"))
        assertEquals(setOf("plain"), people.idsNamed(text = "Conceição"))
    }

    @Test
    fun theWordTheAppUsesForTheReaderFindsThemAndOnlyWhole() = runTest {
        for (typed in listOf(" you ", "YOU", "yo", "your")) search(text = typed)
        assertEquals(
            listOf(setOf("you"), setOf("you"), emptySet(), emptySet()),
            source.searches.map { it.peopleIds },
        )
    }

    private suspend fun search(
        text: String,
        after: LedgerCursorDomain? = null,
        size: Int = LedgerPageDomain.PAGE_SIZE,
    ): AppResult<LedgerPageDomain> =
        searchLedger(
            text = text,
            readerWord = "You",
            accountPeople = accountPeople,
            after = after,
            size = size,
        )
}
