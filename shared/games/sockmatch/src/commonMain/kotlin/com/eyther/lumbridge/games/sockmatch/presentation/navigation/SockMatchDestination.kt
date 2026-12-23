package com.eyther.lumbridge.games.sockmatch.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface SockMatchDestination : NavDestination {
    @Stable @Serializable data object Front : SockMatchDestination

    @Stable @Serializable data object Wash : SockMatchDestination

    @Stable @Serializable data object Drawer : SockMatchDestination

    @Stable @Serializable data object Launderette : SockMatchDestination
}
