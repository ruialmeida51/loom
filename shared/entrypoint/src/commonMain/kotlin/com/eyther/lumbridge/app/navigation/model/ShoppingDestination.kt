package com.eyther.lumbridge.app.navigation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface ShoppingDestination : NavDestination {
    @Stable @Serializable data object Lists : ShoppingDestination

    @Stable
    @Serializable
    data class ScanReceipt(val accountId: String) : ShoppingDestination
}
