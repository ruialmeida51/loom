package com.eyther.lumbridge.app.navigation.push

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object PendingPush {
    private val mutable = MutableStateFlow<PushDestination?>(null)
    val destination = mutable.asStateFlow()

    fun open(householdId: String, route: String, accountId: String? = null) {
        val id = Regex("[0-9a-fA-F-]{36}")
        if (!id.matches(householdId) || route !in listOf("money", "tasks", "insights")) return

        mutable.value = PushDestination(
            householdId = householdId,
            route = route,
            accountId = if (accountId != null && id.matches(accountId)) accountId else null,
        )
    }

    fun clear() {
        mutable.value = null
    }
}
