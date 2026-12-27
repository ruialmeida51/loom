package com.eyther.lumbridge.games.hub.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface GamesDestination : NavDestination {
    @Stable @Serializable data object Overview : GamesDestination

    @Stable @Serializable data object HighScores : GamesDestination

    @Stable @Serializable data object QuietColours : GamesDestination

    @Stable @Serializable data object DustStorm : GamesDestination

    @Stable @Serializable data object ButtonBox : GamesDestination

    @Stable @Serializable data object UpTheStairs : GamesDestination

    @Stable @Serializable data object SockMatch : GamesDestination

    @Stable @Serializable data object CatRunner : GamesDestination

    /** A game that was open when the app closed, and isn't there any more after an update. */
    @Stable @Serializable data object Removed : GamesDestination
}
