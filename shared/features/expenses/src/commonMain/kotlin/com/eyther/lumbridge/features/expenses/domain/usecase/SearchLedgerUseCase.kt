package com.eyther.lumbridge.features.expenses.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.AccountPeopleDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerCursorDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerPageDomain
import com.eyther.lumbridge.features.expenses.domain.model.LedgerSearchDomain
import com.eyther.lumbridge.features.expenses.domain.model.toSearchText
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain

/** Finds expenses by name or payer, and repayments by who was in them, in the whole account. */
class SearchLedgerUseCase(
    private val expenseDataSource: ExpenseDataSource,
    private val context: HouseholdContextDomain,
) {

    /**
     * @param readerWord What the app calls its reader, such as "You". Searching for it finds them.
     * @param after The last record already found; null starts from the newest.
     * @param size How many records to find, so a reload keeps a list as long as it was.
     */
    suspend operator fun invoke(
        text: String,
        readerWord: String,
        accountPeople: AccountPeopleDomain,
        after: LedgerCursorDomain? = null,
        size: Int = LedgerPageDomain.PAGE_SIZE,
    ): AppResult<LedgerPageDomain> = safeCall {
        val title = text.trim()
        val named = accountPeople.idsNamed(text = title)
        val meansReader = title.toSearchText() == readerWord.toSearchText()
        val search = LedgerSearchDomain(
            title = title,
            peopleIds = if (meansReader) named + context.userId else named,
        )
        var found = LedgerPageDomain(nextCursor = after)
        do {
            val page = expenseDataSource
                .searchLedger(
                    accountId = accountPeople.account.id,
                    search = search,
                    after = found.nextCursor,
                    limit = minOf(LedgerPageDomain.RELOAD_CHUNK, size - found.records.size),
                )
                .getOrThrow()
            found = found.append(older = page)
        } while (found.nextCursor != null && found.records.size < size)

        found
    }
}
