package com.eyther.lumbridge.features.settings.data.network

import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.settings.data.network.datasource.CommonSettingsDataSource
import com.eyther.lumbridge.features.settings.domain.model.NotificationPermissionDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class CommonSettingsDataSourceTest {
    @Test
    fun aPhoneThatBlocksNotificationsKeepsTheChoiceToHaveThem() = runTest {
        PlatformStorage.put(key = "notifications-you", value = "true")
        val source = CommonSettingsDataSource(access = SupabaseAccess(null), userId = "you")
        try {
            // Desktop has no notifications, so this stands for a phone that says no.
            assertEquals(
                NotificationPermissionDomain.UNAVAILABLE,
                source.getNotificationPermission().getOrThrow(),
            )
            assertTrue(source.stream().value.notifications)
        } finally {
            PlatformStorage.put(key = "notifications-you", value = null)
        }
    }
}
