package com.eyther.lumbridge.features.expenses.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountBalancesStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountLedgerStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountSpendingUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountOrderStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMonthSpendingStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSelectedExpenseAccountStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RecordSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountOrderUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SelectExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.BalancesHostViewModel
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

/** The Money overview over an in-memory ledger, so writes reach its balances as on the server. */
class MoneyOverviewFixture {
    val ledger = LedgerFixtureDataSource()
    val payments = SettlementFixtureDataSource()

    /** Whether the server saves the repayment even though its reply is lost. */
    var savesDespiteFailure = false

    /** Somewhere else the money can be, which this person may archive. */
    val trip = ExpenseAccountDomain(
        id = "trip",
        name = "Trip",
        currency = "EUR",
        memberIds = setOf("you", "alex"),
        createdBy = "you",
    )

    /** What archiving an account answers, once it does. */
    val archiveResult = CompletableDeferred<AppResult<ExpenseAccountDomain>>()
    private val selection = MutableStateFlow("home")
    private val references = ExpenseFormFixture().apply {
        accountResult.complete(AppResult.Success(account))
        membersResult.complete(AppResult.Success(members))
    }
    private val accounts = object : ExpenseAccountDataSource by references.accounts {
        override fun stream(): Flow<AppResult<List<ExpenseAccountDomain>>> =
            flowOf(AppResult.Success(listOf(references.account, trip)))

        override fun streamSelection(): StateFlow<String> = selection

        override suspend fun selectAccount(id: String): AppResult<Unit> {
            selection.value = id
            return AppResult.Success(Unit)
        }

        override suspend fun saveAccount(
            account: ExpenseAccountDomain,
            newIcon: ExpenseAccountIconDomain?,
        ): AppResult<ExpenseAccountDomain> = archiveResult.await()
    }
    private val household = object : HouseholdDataSource by references.household {
        override fun streamMembers(householdId: String): Flow<AppResult<List<MemberDomain>>> =
            flowOf(AppResult.Success(references.members))

        override fun streamMemberHistory(
            householdId: String,
        ): Flow<AppResult<List<MemberDomain>>> = streamMembers(householdId = householdId)
    }
    private val expenses = object : ExpenseDataSource by ledger {
        override suspend fun recordSettlement(settlement: SettlementDomain): AppResult<Unit> {
            val result = payments.recordSettlement(settlement = settlement)
            if (result is AppResult.Success || savesDespiteFailure)
                move(settlement = settlement, amountMinor = settlement.amountMinor)
            return result
        }

        override suspend fun getSettlement(
            id: String,
            accountId: String,
        ): AppResult<SettlementDomain> = payments.getSettlement(id = id, accountId = accountId)

        override suspend fun removeSettlement(settlement: SettlementDomain): AppResult<Unit> {
            val result = payments.removeSettlement(settlement = settlement)
            if (result is AppResult.Success)
                move(settlement = settlement, amountMinor = -settlement.amountMinor)
            return result
        }
    }

    private val order = ExpenseAccountOrderFixtureDataSource()

    fun viewModel(): BalancesHostViewModel {
        val getSelectedAccount = GetSelectedExpenseAccountStreamUseCase(accounts)
        val getMembers = GetMembersUseCase(household)
        return BalancesHostViewModel(
            getAccountLedgerStreamUseCase = GetAccountLedgerStreamUseCase(
                expenseDataSource = expenses,
                getAccountBalancesStreamUseCase = GetAccountBalancesStreamUseCase(expenses),
                getSelectedExpenseAccountStreamUseCase = getSelectedAccount,
            ),
            getExpenseAccountsStreamUseCase = GetExpenseAccountsStreamUseCase(accounts),
            getExpenseAccountOrderStreamUseCase = GetExpenseAccountOrderStreamUseCase(order),
            saveExpenseAccountOrderUseCase = SaveExpenseAccountOrderUseCase(order),
            selectExpenseAccountUseCase = SelectExpenseAccountUseCase(accounts),
            saveExpenseAccountUseCase = SaveExpenseAccountUseCase(
                expenseAccountDataSource = accounts,
                getMembersUseCase = getMembers,
                context = references.context,
                saveAccountGuestUseCase = SaveAccountGuestUseCase(accounts),
            ),
            deleteExpenseAccountUseCase = DeleteExpenseAccountUseCase(accounts),
            removeSettlementUseCase = RemoveSettlementUseCase(expenses),
            getMembersStreamUseCase = GetMembersStreamUseCase(household),
            getPaymentHandlesUseCase = GetPaymentHandlesUseCase(PaymentHandlesFixtureDataSource()),
            getAccountSpendingUseCase = GetAccountSpendingUseCase(expenses),
            getMonthSpendingStreamUseCase = GetMonthSpendingStreamUseCase(
                expenseDataSource = expenses,
                getSelectedExpenseAccountStreamUseCase = getSelectedAccount,
            ),
            getSettlementUseCase = GetSettlementUseCase(expenses),
            recordSettlementUseCase = RecordSettlementUseCase(
                expenseDataSource = expenses,
                expenseAccountDataSource = accounts,
                members = getMembers,
                context = references.context,
            ),
            context = references.context,
            logManager = LogManager(),
        )
    }

    private fun move(settlement: SettlementDomain, amountMinor: Long) = ledger.write {
        settlements = if (amountMinor > 0) {
            settlements + settlement.copy(createdAt = "2026-11-26T12:00:00Z")
        } else {
            settlements.filterNot { it.id == settlement.id }
        }
        balances = balances +
            (settlement.from to balances.getValue(settlement.from) + amountMinor) +
            (settlement.to to balances.getValue(settlement.to) - amountMinor)
    }
}
