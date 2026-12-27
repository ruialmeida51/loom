package com.eyther.lumbridge.games.duststorm.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface DustStormDestination : NavDestination {
    @Stable @Serializable data object Menu : DustStormDestination

    @Stable @Serializable data object Night : DustStormDestination

    @Stable @Serializable data object Heroes : DustStormDestination
    @Stable @Serializable data object Rooms : DustStormDestination
    @Stable @Serializable data object Shop : DustStormDestination

    @Stable @Serializable data object Finds : DustStormDestination
}
