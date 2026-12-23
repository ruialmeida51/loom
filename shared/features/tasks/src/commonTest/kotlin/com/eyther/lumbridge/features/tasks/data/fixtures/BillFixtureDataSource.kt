package com.eyther.lumbridge.features.tasks.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

/** The bills a plan shows; only the stream is used. */
internal class BillFixtureDataSource(
    private val bills: List<RecurringExpenseDomain> = emptyList(),
) : RecurringExpenseDataSource {
    val useCase = GetActiveBillsStreamUseCase(recurringExpenseDataSource = this)

    override fun stream(accountId: String): Flow<AppResult<List<RecurringExpenseDomain>>> =
        flowOf(AppResult.Success(bills))

    override suspend fun getRule(id: String, accountId: String): AppResult<RecurringExpenseDomain> =
        error("Not used")

    override suspend fun save(rule: RecurringExpenseDomain): AppResult<RecurringExpenseDomain> =
        error("Not used")

    override suspend fun delete(rule: RecurringExpenseDomain): AppResult<Unit> = error("Not used")

    override suspend fun controlSchedule(
        rule: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ): AppResult<RecurringExpenseDomain> = error("Not used")
}

internal fun billFixture(
    id: String,
    nextOn: LocalDate,
    paidBy: String = "you",
): RecurringExpenseDomain =
    RecurringExpenseDomain(
        id = id,
        title = id,
        amountMinor = 3990,
        paidBy = paidBy,
        category = ExpenseCategoryDomain.OTHER,
        nextOn = nextOn,
        anchorDay = nextOn.day,
        active = true,
        cancelled = false,
        createdBy = "you",
        version = 1,
        shares = mapOf("you" to 1995L, "alex" to 1995L),
        accountId = "home",
        splitMethod = ExpenseSplitMethodDomain.EQUAL,
        splitValues = emptyMap(),
    )
