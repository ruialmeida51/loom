package com.eyther.lumbridge.navigation.push.data

import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The notification someone tapped, kept until its household is open. The phone hands it over before
 * anything else is running, so it lives outside the dependency graph.
 */
object PendingPush {
    private const val SAVED_PARTS = 3
    private val householdOrAccountId = Regex("[0-9a-fA-F-]{36}")
    private val mutable = MutableStateFlow<PushDestinationDomain?>(null)
    val destination = mutable.asStateFlow()

    // What the notification said, for the phone to keep while it waits.
    private var content: List<String> = emptyList()

    fun open(householdId: String, route: String, accountId: String? = null) {
        if (!householdOrAccountId.matches(householdId)) return
        val account = if (accountId != null && householdOrAccountId.matches(accountId)) accountId
        else null
        val opened = destinationOf(householdId = householdId, route = route, accountId = account)
        if (opened == null) return
        content = listOf(householdId, route, account.orEmpty())
        mutable.value = opened
    }

    /** What still waits, to hand to [restore] if the phone closes the app; empty when nothing. */
    fun saved(): List<String> = if (mutable.value == null) emptyList() else content

    /** A notification tapped since then comes first. */
    fun restore(saved: List<String>) {
        if (saved.size != SAVED_PARTS || mutable.value != null) return
        val (householdId, route, accountId) = saved
        open(householdId = householdId, route = route, accountId = accountId)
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
