package com.eyther.lumbridge.games.hub.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface GamesDestination : NavDestination {
    @Stable @Serializable data object Overview : GamesDestination

    @Stable @Serializable data object QuietColours : GamesDestination

    @Stable @Serializable data object NestGuard : GamesDestination

    @Stable @Serializable data object DustStorm : GamesDestination

    @Stable @Serializable data object ButtonBox : GamesDestination

    @Stable @Serializable data object UpTheStairs : GamesDestination

    @Stable @Serializable data object WarOfTheSheds : GamesDestination
}
