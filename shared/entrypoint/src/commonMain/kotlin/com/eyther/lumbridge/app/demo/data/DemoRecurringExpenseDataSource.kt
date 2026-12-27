package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.errors.RecurringExpenseError
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DemoRecurringExpenseDataSource(private val store: DemoHouseholdStore) :
    RecurringExpenseDataSource {
    override fun stream(accountId: String) =
        store.recurring.map { rules ->
            AppResult.Success(
                rules
                    .filter { it.accountId.ifBlank { store.context.id } == accountId }
                    .map { it.copy(accountId = accountId) },
            )
        }

    override suspend fun getRule(id: String, accountId: String): AppResult<RecurringExpenseDomain> =
        safeCall {
            store.recurring.value.firstOrNull { it.id == id && it.accountId == accountId }
                ?: throw RecurringExpenseError.NotFound()
        }

    override suspend fun save(rule: RecurringExpenseDomain): AppResult<RecurringExpenseDomain> =
        safeCall {
            val current = store.recurring.value.firstOrNull { it.id == rule.id }
                ?: throw RecurringExpenseError.NotFound()
            if (current.version != rule.version) throw RecurringExpenseError.Changed()
            if (current.cancelled) throw RecurringExpenseError.Cancelled()
            val saved = rule.copy(active = current.active, version = current.version + 1)
            store.recurring.update { rules -> rules.map { if (it.id == saved.id) saved else it } }
            saved
        }

    override suspend fun delete(rule: RecurringExpenseDomain): AppResult<Unit> = safeCall {
        val current = store.recurring.value.firstOrNull { it.id == rule.id } ?: return@safeCall Unit
        if (current.version != rule.version) throw RecurringExpenseError.Changed()
        store.recurring.update { rules -> rules.filterNot { it.id == rule.id } }
    }

    override suspend fun controlSchedule(
        rule: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) = safeCall {
        val current = store.recurring.value.firstOrNull { it.id == rule.id }
            ?: throw RecurringExpenseError.NotFound()
        if (current.cancelled) throw RecurringExpenseError.Cancelled()
        if (current.version != rule.version) throw RecurringExpenseError.Changed()
        val saved = when (action) {
            RecurringExpenseActionDomain.CANCEL ->
                current.copy(active = false, cancelled = true, version = current.version + 1)
            RecurringExpenseActionDomain.PAUSE,
            RecurringExpenseActionDomain.RESUME ->
                current.repeating(
                    on = action == RecurringExpenseActionDomain.RESUME,
                    today = today(store.context.timeZone),
                )
        }
        store.recurring.update { it.map { old -> if (old.id == saved.id) saved else old } }
        saved
    }
}
