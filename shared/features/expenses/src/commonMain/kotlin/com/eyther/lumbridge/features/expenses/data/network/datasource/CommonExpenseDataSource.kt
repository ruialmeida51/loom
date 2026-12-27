package com.eyther.lumbridge.features.expenses.data.network.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.data.network.asApiResult
import com.eyther.lumbridge.core.data.network.safeApiCall
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.expenses.data.network.mapper.toBalances
import com.eyther.lumbridge.features.expenses.data.network.mapper.toDomain
import com.eyther.lumbridge.features.expenses.data.network.mapper.toExpenseError
import com.eyther.lumbridge.features.expenses.data.network.mapper.toMonthSpending
import com.eyther.lumbridge.features.expenses.data.network.mapper.toRemoveRequest
import com.eyther.lumbridge.features.expenses.data.network.mapper.toRepeatRequest
import com.eyther.lumbridge.features.expenses.data.network.mapper.toRequest
import com.eyther.lumbridge.features.expenses.data.network.mapper.toSaveRequest
import com.eyther.lumbridge.features.expenses.data.network.mapper.toSearchPattern
import com.eyther.lumbridge.features.expenses.data.network.mapper.toSpending
import com.eyther.lumbridge.features.expenses.data.network.model.request.DeleteExpenseRequest
import com.eyther.lumbridge.features.expenses.data.network.model.response.AccountBalanceResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.AccountMonthSpendingResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.AccountSpendingResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.ExpenseResponse
import com.eyther.lumbridge.features.expenses.data.network.model.response.SettlementResponse
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.AccountSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerSearchDomain
import com.eyther.lumbridge.features.expenses.domain.model.MonthSpendingDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class CommonExpenseDataSource(
    private val access: SupabaseAccess,
    private val context: HouseholdContextDomain,
) : ExpenseDataSource {
    override fun streamBalances(accountId: String): Flow<AppResult<Map<String, Long>>> =
        access
            .watch {
                access
                    .requireClient()
                    .from("account_balances")
                    .select {
                        filter {
                            eq("household_id", context.id)
                            eq("account_id", accountId.ifBlank { context.id })
                        }
                    }
                    .decodeList<AccountBalanceResponse>()
                    .toBalances()
            }
            .asApiResult(mapError = Exception::toExpenseError, retryTransientFailures = true)

    override suspend fun getSpending(accountId: String): AppResult<AccountSpendingDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.read {
                access
                    .requireClient()
                    .from("account_spending")
                    .select {
                        filter {
                            eq("household_id", context.id)
                            eq("account_id", accountId.ifBlank { context.id })
                        }
                    }
                    .decodeList<AccountSpendingResponse>()
                    .toSpending()
            }
        }

    override fun streamMonthSpending(
        accountId: String,
        month: LocalDate,
    ): Flow<AppResult<MonthSpendingDomain>> =
        access
            .watch {
                access
                    .requireClient()
                    .from("account_month_spending")
                    .select {
                        filter {
                            eq("household_id", context.id)
                            eq("account_id", accountId.ifBlank { context.id })
                            eq("month", LocalDate(month.year, month.month, day = 1).toString())
                        }
                    }
                    .decodeList<AccountMonthSpendingResponse>()
                    .toMonthSpending()
            }
            .asApiResult(mapError = Exception::toExpenseError, retryTransientFailures = true)

    override fun streamLedgerPage(
        accountId: String,
        limit: Int,
    ): Flow<AppResult<LedgerPageDomain>> =
        access
            .watch { selectLedgerPage(accountId = accountId, after = null, limit = limit) }
            .asApiResult(mapError = Exception::toExpenseError, retryTransientFailures = true)

    override suspend fun getLedgerPage(
        accountId: String,
        after: LedgerCursorDomain,
        limit: Int,
    ): AppResult<LedgerPageDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.read { selectLedgerPage(accountId = accountId, after = after, limit = limit) }
        }

    override suspend fun searchLedger(
        accountId: String,
        search: LedgerSearchDomain,
        after: LedgerCursorDomain?,
        limit: Int,
    ): AppResult<LedgerPageDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.read {
                selectLedgerPage(
                    accountId = accountId,
                    after = after,
                    limit = limit,
                    search = search,
                )
            }
        }

    /**
     * Keyset pagination on (created_at desc, id) rather than offsets: records added or deleted
     * while someone scrolls do not shift later pages, so nothing is skipped or shown twice, and
     * each page reads from the newest-first index instead of counting past every earlier row.
     * Both tables take the same cursor, and one extra candidate from each says whether more exist.
     * A [search] narrows both; one that names nobody cannot match a repayment, so none are read.
     */
    private suspend fun selectLedgerPage(
        accountId: String,
        after: LedgerCursorDomain?,
        limit: Int,
        search: LedgerSearchDomain? = null,
    ): LedgerPageDomain = coroutineScope {
        val client = access.requireClient()
        val scope = accountId.ifBlank { context.id }
        val expenses = async {
            client
                .from("account_expenses_with_shares")
                .select {
                    filter {
                        eq("household_id", context.id)
                        eq("account_id", scope)
                        when {
                            search != null -> expenseMatches(search = search, after = after)
                            after != null -> enteredBefore(cursor = after)
                        }
                    }
                    order(column = "created_at", order = Order.DESCENDING)
                    order(column = "id", order = Order.ASCENDING)
                    limit(count = limit + 1L)
                }
                .decodeList<ExpenseResponse>()
                .map { it.toDomain() }
        }
        val settlements = async {
            if (search?.peopleIds?.isEmpty() == true) return@async emptyList()
            client
                .from("settlements")
                .select {
                    filter {
                        eq("household_id", context.id)
                        eq("account_id", scope)
                        when {
                            search != null -> repaymentMatches(search = search, after = after)
                            after != null -> enteredBefore(cursor = after)
                        }
                    }
                    order(column = "created_at", order = Order.DESCENDING)
                    order(column = "id", order = Order.ASCENDING)
                    limit(count = limit + 1L)
                }
                .decodeList<SettlementResponse>()
                .map { it.toDomain() }
        }
        LedgerPageDomain.merge(
            expenses = expenses.await(),
            settlements = settlements.await(),
            limit = limit,
        )
    }

    /** Rows after [cursor] in (created_at desc, id) order. */
    private fun PostgrestFilterBuilder.enteredBefore(cursor: LedgerCursorDomain) {
        or {
            lt("created_at", cursor.createdAt.toString())
            and {
                eq("created_at", cursor.createdAt.toString())
                gt("id", cursor.id)
            }
        }
    }

    /** A query keeps only its last `or`, so the match and the cursor go inside one `and`. */
    private fun PostgrestFilterBuilder.expenseMatches(
        search: LedgerSearchDomain,
        after: LedgerCursorDomain?,
    ) {
        and {
            or {
                regexIMatch("title", search.title.toSearchPattern())
                if (search.peopleIds.isNotEmpty()) isIn("paid_by", search.peopleIds.toList())
            }
            if (after != null) enteredBefore(cursor = after)
        }
    }

    private fun PostgrestFilterBuilder.repaymentMatches(
        search: LedgerSearchDomain,
        after: LedgerCursorDomain?,
    ) {
        and {
            or {
                isIn("from_user", search.peopleIds.toList())
                isIn("to_user", search.peopleIds.toList())
            }
            if (after != null) enteredBefore(cursor = after)
        }
    }

    override suspend fun getExpense(id: String, accountId: String): AppResult<ExpenseDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access
                .read { client ->
                    client.from("account_expenses_with_shares").select {
                        filter {
                            eq("household_id", context.id)
                            eq("account_id", accountId)
                            eq("id", id)
                        }
                    }
                }
                .decodeSingleOrNull<ExpenseResponse>()
                ?.toDomain()
                ?: throw CommonError.NotFound()
        }

    override suspend fun getSettlement(id: String, accountId: String): AppResult<SettlementDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access
                .read { client ->
                    client.from("settlements").select {
                        filter {
                            eq("household_id", context.id)
                            eq("account_id", accountId)
                            eq("id", id)
                        }
                    }
                }
                .decodeSingleOrNull<SettlementResponse>()
                ?.toDomain()
                ?: throw CommonError.NotFound()
        }

    override suspend fun saveExpense(expense: ExpenseDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.write { client ->
                client
                    .postgrest
                    .rpc("save_account_expense", expense.toRequest(householdId = context.id))
            }
            Unit
        }

    override suspend fun saveExpenseAndSetRepeat(
        expense: ExpenseDomain,
        repeats: Boolean,
    ): AppResult<Unit> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.write { client ->
                client
                    .postgrest
                    .rpc(
                        "save_expense_and_set_repeat",
                        expense.toRepeatRequest(householdId = context.id, repeats = repeats),
                    )
            }
            Unit
        }

    override suspend fun deleteExpense(expense: ExpenseDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toExpenseError) {
            val request = DeleteExpenseRequest(
                householdId = context.id,
                accountId = expense.accountId,
                id = expense.id,
                version = expense.version,
            )
            access.write { client ->
                client.postgrest.rpc("delete_account_expense", request)
            }
            Unit
        }

    override suspend fun recordSettlement(settlement: SettlementDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.write { client ->
                client
                    .postgrest
                    .rpc(
                        "record_account_settlement",
                        settlement.toRequest(householdId = context.id),
                    )
            }
            Unit
        }

    override suspend fun saveSettlement(settlement: SettlementDomain): AppResult<SettlementDomain> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.write { client ->
                client
                    .postgrest
                    .rpc(
                        "save_account_settlement",
                        settlement.toSaveRequest(householdId = context.id),
                    ) {
                        single()
                    }
                    .decodeAs<SettlementResponse>()
                    .toDomain()
            }
        }

    override suspend fun removeSettlement(settlement: SettlementDomain): AppResult<Unit> =
        safeApiCall(mapError = Exception::toExpenseError) {
            access.write { client ->
                client
                    .postgrest
                    .rpc(
                        "delete_account_settlement",
                        settlement.toRemoveRequest(householdId = context.id),
                    )
            }
            Unit
        }
}
