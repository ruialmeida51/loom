package com.eyther.lumbridge.features.insights.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.AccountSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseGuestDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseLedgerStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpensesStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSelectedExpenseAccountStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSettlementsStreamUseCase
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.insights.domain.datasource.StatementDataSource
import com.eyther.lumbridge.features.insights.domain.datasource.StatementExportDataSource
import com.eyther.lumbridge.features.insights.domain.usecase.ExportStatementUseCase
import com.eyther.lumbridge.features.insights.domain.usecase.GetMonthlyStatementStreamUseCase
import com.eyther.lumbridge.features.insights.domain.usecase.SaveStatementUseCase
import com.eyther.lumbridge.features.insights.presentation.viewmodel.InsightsScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsScreenViewModelTest {

    @Test
    fun exportKeepsTheDisplayedStatementWhenTheMonthOrLedgerChangesBeforeSharing() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val context =
            HouseholdContextDomain(
                id = "household",
                userId = "member",
                name = "Home",
                currency = "EUR",
                timeZone = "UTC",
            )
        val expenses =
            MutableStateFlow<AppResult<List<ExpenseDomain>>>(AppResult.Success(emptyList()))
        val expenseSource =
            object : ExpenseDataSource {
                override fun streamExpenses(accountId: String) = expenses

                override fun streamSettlements(accountId: String) =
                    flowOf(AppResult.Success(emptyList<SettlementDomain>()))

                override fun streamBalances(accountId: String): Flow<AppResult<Map<String, Long>>> =
                    error("Not used")

                override suspend fun getSpending(accountId: String): AppResult<AccountSpendingDomain> =
                    error("Not used")

                override fun streamLedgerPage(
                    accountId: String,
                    limit: Int,
                ): Flow<AppResult<LedgerPageDomain>> = error("Not used")

                override suspend fun getLedgerPage(
                    accountId: String,
                    after: LedgerCursorDomain,
                    limit: Int,
                ): AppResult<LedgerPageDomain> = error("Not used")

                override suspend fun saveExpense(expense: ExpenseDomain): AppResult<Unit> =
                    AppResult.Success(Unit)

                override suspend fun getSettlement(
                    id: String,
                    accountId: String,
                ): AppResult<SettlementDomain> = error("Not used")

                override suspend fun getExpense(
                    id: String,
                    accountId: String,
                ): AppResult<ExpenseDomain> = error("Not used by statement reads")

                override suspend fun deleteExpense(expense: ExpenseDomain): AppResult<Unit> =
                    error("Not used by statement reads")

                override suspend fun saveSettlement(
                    settlement: SettlementDomain,
                ): AppResult<SettlementDomain> = AppResult.Success(settlement)

                override suspend fun removeSettlement(
                    settlement: SettlementDomain,
                ): AppResult<Unit> = AppResult.Success(Unit)

                override suspend fun recordSettlement(
                    settlement: SettlementDomain,
                ): AppResult<Unit> = AppResult.Success(Unit)
            }
        val account =
            ExpenseAccountDomain(
                id = context.id,
                name = "Everyday",
                currency = "EUR",
                memberIds = setOf(context.userId),
                isDefault = true,
            )
        val accounts =
            object : ExpenseAccountDataSource {
                override fun stream() = flowOf(AppResult.Success(listOf(account)))

                override fun streamSelection() = MutableStateFlow(context.id)

                override suspend fun getAccount(id: String) = AppResult.Success(account)

                override suspend fun selectAccount(id: String): AppResult<Unit> =
                    AppResult.Success(Unit)

                override suspend fun deleteAccount(account: ExpenseAccountDomain): AppResult<Unit> =
                    AppResult.Success(Unit)

                override suspend fun saveAccount(account: ExpenseAccountDomain) =
                    AppResult.Success(account)

                override suspend fun saveGuest(accountId: String, guest: ExpenseGuestDomain) =
                    AppResult.Success(account)

                override suspend fun setIcon(accountId: String, icon: ExpenseAccountIconDomain?): AppResult<ExpenseAccountDomain> =

                    error("Not used")


                override suspend fun removeGuest(accountId: String, guest: ExpenseGuestDomain) =
                    AppResult.Success(account)
            }
        val statementSource =
            object : StatementDataSource {
                override suspend fun saveStatement(
                    month: String,
                    accountId: String,
                ): AppResult<Unit> = AppResult.Success(Unit)
            }
        val finishSharing = CompletableDeferred<Unit>()
        var exportedFilename: String? = null
        var exportedContent: String? = null
        var exportedTitle: String? = null
        val exportSource =
            object : StatementExportDataSource {
                override suspend fun export(
                    filename: String,
                    content: String,
                    title: String,
                ): AppResult<Unit> {
                    exportedFilename = filename
                    exportedContent = content
                    exportedTitle = title
                    finishSharing.await()
                    return AppResult.Success(Unit)
                }
            }
        val viewModel =
            InsightsScreenViewModel(
                getMonthlyStatementStreamUseCase =
                    GetMonthlyStatementStreamUseCase(
                        getExpenseLedgerStreamUseCase =
                            GetExpenseLedgerStreamUseCase(
                                getSelectedExpenseAccountStreamUseCase =
                                    GetSelectedExpenseAccountStreamUseCase(
                                        expenseAccountDataSource = accounts,
                                    ),
                                getExpensesStreamUseCase =
                                    GetExpensesStreamUseCase(expenseDataSource = expenseSource),
                                getSettlementsStreamUseCase =
                                    GetSettlementsStreamUseCase(expenseDataSource = expenseSource),
                            ),
                        context = context,
                    ),
                saveStatementUseCase = SaveStatementUseCase(statementDataSource = statementSource),
                context = context,
                exportStatementUseCase =
                    ExportStatementUseCase(statementExportDataSource = exportSource),
            )

        try {
            backgroundScope.launch { viewModel.state.collect() }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val displayedMonth = viewModel.state.value.month
            expenses.value =
                AppResult.Success(
                    listOf(
                        ExpenseDomain(
                            id = "rent",
                            title = "Rent",
                            amountMinor = 10000,
                            paidBy = context.userId,
                            category = ExpenseCategoryDomain.HOME,
                            occurredOn = LocalDate.parse("$displayedMonth-01"),
                            shares = mapOf(context.userId to 10000L),
                        ),
                    ),
                )
            runCurrent()

            viewModel.onExportStatement(
                summaryHeader = "mes,moeda,total,pago,parte,inicial,final",
                expenseHeader = "data,descricao,categoria,valor,parte",
                title = "Extrato mensal",
            )
            viewModel.onPreviousMonth()
            expenses.value = AppResult.Success(emptyList())
            runCurrent()

            val content = assertNotNull(exportedContent)
            assertEquals("loom-$displayedMonth.csv", exportedFilename)
            assertEquals("Extrato mensal", exportedTitle)
            assertTrue(content.startsWith("mes,moeda,total,pago,parte,inicial,final\r\n"))
            assertTrue(content.contains("data,descricao,categoria,valor,parte\r\n"))
            assertTrue(content.contains("$displayedMonth-01,\"Rent\",\"Home\",10000,10000"))
            assertNotEquals(displayedMonth, viewModel.state.value.month)

            finishSharing.complete(Unit)
            runCurrent()
        } finally {
            viewModel.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }
}
