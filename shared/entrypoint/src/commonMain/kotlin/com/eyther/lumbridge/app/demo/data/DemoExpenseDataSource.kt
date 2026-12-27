package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.errors.SettlementError
import com.eyther.lumbridge.features.expenses.domain.model.AccountSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.HouseholdLedgerDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerRecordDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerSearchDomain
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.MonthlyRecurrenceDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.core.domain.today
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

class DemoExpenseDataSource(private val store: DemoHouseholdStore) : ExpenseDataSource {

    /** Adds the account up in memory, as the server's balances view does. */
    override fun streamBalances(accountId: String): Flow<AppResult<Map<String, Long>>> =
        combine(store.expenses, store.settlements) { expenses, settlements ->
            safeCall {
                HouseholdLedgerDomain.balances(
                    expenses = accountExpenses(expenses = expenses, accountId = accountId),
                    settlements = accountSettlements(
                        settlements = settlements,
                        accountId = accountId,
                    ),
                )
            }
        }

    override suspend fun getSpending(accountId: String): AppResult<AccountSpendingDomain> =
        safeCall {
            val expenses = accountExpenses(expenses = store.expenses.value, accountId = accountId)
            AccountSpendingDomain(
                paidByPerson = expenses
                    .groupBy { it.paidBy }
                    .mapValues { (_, paid) -> paid.sumOf { it.amountMinor } },
                expenseCount = expenses.size.toLong(),
            )
        }

    override fun streamMonthSpending(
        accountId: String,
        month: LocalDate,
    ): Flow<AppResult<MonthSpendingDomain>> =
        store.expenses.map { expenses ->
            val shares = accountExpenses(expenses = expenses, accountId = accountId)
                .filter {
                    it.occurredOn.year == month.year && it.occurredOn.month == month.month
                }
                .flatMap { it.shares.entries }
            AppResult.Success(
                MonthSpendingDomain(
                    shares = shares
                        .groupBy { it.key }
                        .mapValues { (_, share) -> share.sumOf { it.value } },
                ),
            )
        }

    override fun streamLedgerPage(
        accountId: String,
        limit: Int,
    ): Flow<AppResult<LedgerPageDomain>> =
        combine(store.expenses, store.settlements) { expenses, settlements ->
            AppResult.Success(
                LedgerPageDomain.merge(
                    expenses = accountExpenses(expenses = expenses, accountId = accountId),
                    settlements = accountSettlements(
                        settlements = settlements,
                        accountId = accountId,
                    ),
                    limit = limit,
                ),
            )
        }

    override suspend fun getLedgerPage(
        accountId: String,
        after: LedgerCursorDomain,
        limit: Int,
    ): AppResult<LedgerPageDomain> = safeCall {
        page(accountId = accountId, limit = limit) { it.isAfter(cursor = after) }
    }

    override suspend fun searchLedger(
        accountId: String,
        search: LedgerSearchDomain,
        after: LedgerCursorDomain?,
        limit: Int,
    ): AppResult<LedgerPageDomain> = safeCall {
        page(accountId = accountId, limit = limit) { record ->
            search.matches(record = record) && (after == null || record.isAfter(cursor = after))
        }
    }

    private fun page(
        accountId: String,
        limit: Int,
        includes: (record: LedgerRecordDomain) -> Boolean,
    ): LedgerPageDomain =
        LedgerPageDomain.merge(
            expenses = accountExpenses(expenses = store.expenses.value, accountId = accountId)
                .filter { includes(LedgerRecordDomain.Purchase(expense = it)) },
            settlements = accountSettlements(
                settlements = store.settlements.value,
                accountId = accountId,
            )
                .filter { includes(LedgerRecordDomain.Repayment(settlement = it)) },
            limit = limit,
        )

    private fun accountExpenses(
        expenses: List<ExpenseDomain>,
        accountId: String,
    ): List<ExpenseDomain> {
        val account = accountId.ifBlank { store.context.id }
        return expenses
            .filter { it.accountId.ifBlank { store.context.id } == account }
            .map {
                it.copy(
                    accountId = account,
                    version = maxOf(1, it.version),
                    createdBy = it.createdBy.ifBlank { store.context.userId },
                    hasReceipt = store.expenseReceipts[it.id]?.objectPath != null,
                )
            }
    }

    private fun accountSettlements(
        settlements: List<SettlementDomain>,
        accountId: String,
    ): List<SettlementDomain> {
        val account = accountId.ifBlank { store.context.id }
        return settlements
            .filter { it.accountId.ifBlank { store.context.id } == account }
            .map { it.copy(accountId = account) }
    }

    override suspend fun saveExpense(expense: ExpenseDomain) = safeCall {
        val new = store.expenses.value.none { it.id == expense.id }
        val newBillId = if (new && expense.recurring) addBill(expense) else null
        put(expense = expense, billId = newBillId)
    }

    override suspend fun saveExpenseAndSetRepeat(
        expense: ExpenseDomain,
        repeats: Boolean,
    ) = safeCall {
        val billId = store.expenses.value.firstOrNull { it.id == expense.id }?.billId
        val bill = liveBill(id = billId)
        if (bill != null) {
            store.recurring.update { rules ->
                rules.map { if (it.id == bill.id) it.repeating(on = repeats) else it }
            }
        }
        val newBillId = if (bill == null && repeats) addBill(expense) else null
        put(expense = expense, billId = newBillId)
    }

    /** @param billId A bill that was just made from it; null keeps the one it has. */
    private fun put(expense: ExpenseDomain, billId: String?) {
        val previous = store.expenses.value.firstOrNull { it.id == expense.id }
        val saved = expense.copy(
            version = expense.version + 1,
            // Like the server, an edit keeps the original entry time and a new record gets now.
            createdAt = previous?.createdAt ?: Clock.System.now().toString(),
            recurring = expense.recurring || billId != null,
            billId = billId ?: previous?.billId,
        )
        store.expenses.update { expenses -> expenses.filterNot { it.id == saved.id } + saved }
    }

    private fun addBill(expense: ExpenseDomain): String {
        val date = expense.occurredOn
        val bill = RecurringExpenseDomain(
            newId(),
            expense.title,
            expense.amountMinor,
            expense.paidBy,
            expense.category,
            MonthlyRecurrenceDomain.resumeOn(
                nextOn = MonthlyRecurrenceDomain.nextAfter(date, date.day),
                today = today(store.context.timeZone),
                anchorDay = date.day,
            ),
            date.day,
            true,
            false,
            store.context.userId,
            1,
            expense.shares,
            accountId = expense.accountId,
            splitMethod = expense.splitMethod,
            splitValues = expense.splitValues,
        )
        store.recurring.update { it + bill }
        return bill.id
    }

    private fun RecurringExpenseDomain.repeating(on: Boolean): RecurringExpenseDomain =
        copy(
            active = on,
            version = version + 1,
            nextOn = if (on) {
                MonthlyRecurrenceDomain.resumeOn(
                    nextOn = nextOn,
                    today = today(store.context.timeZone),
                    anchorDay = anchorDay,
                )
            } else {
                nextOn
            },
        )

    private fun liveBill(id: String?): RecurringExpenseDomain? =
        store.recurring.value.firstOrNull { it.id == id && !it.cancelled }

    /** As the server answers: only a bill that is still there, and whether it is running. */
    private fun ExpenseDomain.withBill(): ExpenseDomain {
        val bill = liveBill(id = billId)
        return copy(billId = bill?.id, repeats = bill?.active == true)
    }

    override suspend fun getExpense(id: String, accountId: String) = safeCall {
        store.expenses.value
            .firstOrNull { it.id == id && it.accountId.ifBlank { store.context.id } == accountId }
            ?.let {
                it.copy(
                    accountId = accountId,
                    version = maxOf(1, it.version),
                    createdBy = it.createdBy.ifBlank { store.context.userId },
                )
                    .withBill()
            }
            ?: throw CommonError.NotFound()
    }

    override suspend fun deleteExpense(expense: ExpenseDomain): AppResult<Unit> = safeCall {
        store.expenses.update { expenses -> expenses.filterNot { it.id == expense.id } }
    }

    override suspend fun getSettlement(id: String, accountId: String): AppResult<SettlementDomain> =
        safeCall {
            store.settlements.value
                .firstOrNull {
                    it.id == id && it.accountId.ifBlank { store.context.id } == accountId
                }
                ?.copy(accountId = accountId)
                ?: throw CommonError.NotFound()
        }

    override suspend fun saveSettlement(settlement: SettlementDomain) = safeCall {
        val before = store.settlements.value.first { it.id == settlement.id }
        requireDomain(before.version == settlement.version) { SettlementError.Changed() }
        val saved = settlement.copy(
            version = before.version + 1,
            createdBy = before.createdBy,
            createdAt = before.createdAt,
        )
        store.settlements.update { values -> values.map { if (it.id == saved.id) saved else it } }
        saved
    }

    override suspend fun removeSettlement(settlement: SettlementDomain) = safeCall {
        val before = store.settlements.value.firstOrNull { it.id == settlement.id }
        requireDomain(before == null || before.version == settlement.version) {
            SettlementError.Changed()
        }
        store.settlements.update { values -> values.filterNot { it.id == settlement.id } }
    }

    override suspend fun recordSettlement(settlement: SettlementDomain) = safeCall {
        store.settlements.update {
            it.filterNot { row -> row.id == settlement.id } +
                settlement.copy(
                    version = 1,
                    createdBy = store.context.userId,
                    createdAt = Clock.System.now().toString(),
                )
        }
        Unit
    }
}
