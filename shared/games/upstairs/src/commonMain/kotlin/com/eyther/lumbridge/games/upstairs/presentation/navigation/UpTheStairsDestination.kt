package com.eyther.lumbridge.games.upstairs.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import com.eyther.lumbridge.games.upstairs.domain.climb.Unlocks
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface UpTheStairsDestination : NavDestination {
    @Stable @Serializable data object Menu : UpTheStairsDestination

    @Stable @Serializable data object Climb : UpTheStairsDestination

    @Stable @Serializable data object Unlocks : UpTheStairsDestination
}
