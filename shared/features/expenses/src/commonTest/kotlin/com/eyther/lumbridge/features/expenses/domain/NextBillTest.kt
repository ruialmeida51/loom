package com.eyther.lumbridge.features.expenses.domain

import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.expenses.data.fixtures.RecurringExpenseFixtureDataSource
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetNextBillStreamUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate

class NextBillTest {
    private val source = RecurringExpenseFixtureDataSource()
    private val getNextBillStreamUseCase = GetNextBillStreamUseCase(
        getActiveBillsStreamUseCase = GetActiveBillsStreamUseCase(
            recurringExpenseDataSource = source,
        ),
    )

    @Test
    fun theSoonestActiveBillOfTheAccountIsNext() = runTest {
        source.rules = listOf(
            bill(id = "rent", nextOn = "2030-02-01"),
            bill(id = "internet", nextOn = "2030-01-22"),
            bill(id = "paused", nextOn = "2030-01-02").copy(active = false),
            bill(id = "cancelled", nextOn = "2030-01-03").copy(cancelled = true),
            bill(id = "trip", nextOn = "2030-01-04").copy(accountId = "trip"),
        )

        assertEquals("internet", getNextBillStreamUseCase("home").first().getOrThrow()?.id)
    }

    @Test
    fun withoutAnActiveBillThereIsNoNextOne() = runTest {
        source.rules = listOf(bill(id = "paused", nextOn = "2030-01-02").copy(active = false))

        assertNull(getNextBillStreamUseCase("home").first().getOrThrow())
    }

    @Test
    fun aBillComesBackEveryMonthOnItsOwnDay() {
        val rent = bill(id = "rent", nextOn = "2030-01-31").copy(anchorDay = 31)
        assertEquals(
            listOf("2030-01-31", "2030-02-28", "2030-03-31"),
            rent.dueDates(until = LocalDate(2030, 3, 31)).map { it.toString() },
        )
        assertEquals(emptyList(), rent.dueDates(until = LocalDate(2030, 1, 30)))
    }

    private fun bill(id: String, nextOn: String) =
        source.rule.copy(
            id = id,
            nextOn = LocalDate.parse(nextOn),
            active = true,
        )
}
