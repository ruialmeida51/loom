package com.eyther.lumbridge.features.expenses.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.domain.model.AccountSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerSearchDomain
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface ExpenseDataSource {
    /** Everyone's balance in the account, added up by the server over its whole history. */
    fun streamBalances(accountId: String = ""): Flow<AppResult<Map<String, Long>>>

    /** What was spent in an account and who paid it. */
    suspend fun getSpending(accountId: String): AppResult<AccountSpendingDomain>

    /** What was spent in the calendar month of [month], and how much of it was each person's. */
    fun streamMonthSpending(
        accountId: String,
        month: LocalDate,
    ): Flow<AppResult<MonthSpendingDomain>>

    /** The account's newest [limit] expenses and repayments; reloads after this app's writes. */
    fun streamLedgerPage(accountId: String, limit: Int): Flow<AppResult<LedgerPageDomain>>

    /** Up to [limit] expenses and repayments entered before [after], newest first. */
    suspend fun getLedgerPage(
        accountId: String,
        after: LedgerCursorDomain,
        limit: Int,
    ): AppResult<LedgerPageDomain>

    /**
     * Up to [limit] records of the account that match [search], newest first, entered before
     * [after] when there is one.
     */
    suspend fun searchLedger(
        accountId: String,
        search: LedgerSearchDomain,
        after: LedgerCursorDomain?,
        limit: Int,
    ): AppResult<LedgerPageDomain>

    suspend fun saveExpense(expense: ExpenseDomain): AppResult<Unit>

    /**
     * Saves an edit and starts or stops the repeating with it. Stopping pauses its bill, and
     * starting carries on with that one or makes a new one from the expense.
     */
    suspend fun saveExpenseAndSetRepeat(expense: ExpenseDomain, repeats: Boolean): AppResult<Unit>

    suspend fun getExpense(id: String, accountId: String): AppResult<ExpenseDomain>

    suspend fun getSettlement(id: String, accountId: String): AppResult<SettlementDomain>

    suspend fun deleteExpense(expense: ExpenseDomain): AppResult<Unit>

    suspend fun recordSettlement(settlement: SettlementDomain): AppResult<Unit>

    suspend fun saveSettlement(settlement: SettlementDomain): AppResult<SettlementDomain>

    suspend fun removeSettlement(settlement: SettlementDomain): AppResult<Unit>
}
