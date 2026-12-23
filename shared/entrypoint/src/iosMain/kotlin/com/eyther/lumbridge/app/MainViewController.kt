package com.eyther.lumbridge.app

import androidx.compose.ui.window.ComposeUIViewController
import com.eyther.lumbridge.features.settings.data.notifications.NativePushBridge
import com.eyther.lumbridge.navigation.push.data.PendingPush

fun MainViewController() = ComposeUIViewController { LoomApp() }

fun registerApnsToken(token: String) {
    NativePushBridge.setToken(token, "apns")
}

fun openPush(householdId: String, route: String, accountId: String?) {
    PendingPush.open(householdId = householdId, route = route, accountId = accountId)
}
