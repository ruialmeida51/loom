package com.eyther.lumbridge.navigation.push.data

import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The notification someone tapped, kept until its household is open. The phone hands it over before
 * anything else is running, so it lives outside the dependency graph.
 */
object PendingPush {
    private val householdOrAccountId = Regex("[0-9a-fA-F-]{36}")
    private val mutable = MutableStateFlow<PushDestinationDomain?>(null)
    val destination = mutable.asStateFlow()

    fun open(householdId: String, route: String, accountId: String? = null) {
        if (!householdOrAccountId.matches(householdId)) return
        val account = if (accountId != null && householdOrAccountId.matches(accountId)) accountId
        else null
        val opened = destinationOf(householdId = householdId, route = route, accountId = account)
        if (opened != null) mutable.value = opened
    }

    fun clear() {
        mutable.value = null
    }

    // The server decides the routes: chores arrive as "reminders" too, and balances as "insights".
    private fun destinationOf(
        householdId: String,
        route: String,
        accountId: String?,
    ): PushDestinationDomain? =
        when (route) {
            "money" ->
                PushDestinationDomain.Money(householdId = householdId, accountId = accountId)
            "insights" ->
                PushDestinationDomain.Balances(householdId = householdId, accountId = accountId)
            "tasks",
            "reminders",
            -> PushDestinationDomain.Tasks(householdId = householdId)
            "savings" -> PushDestinationDomain.Savings(householdId = householdId)
            "wishlists" -> PushDestinationDomain.Wishlists(householdId = householdId)
            else -> null
        }
}
