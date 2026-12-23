package com.eyther.lumbridge.games.shedwar.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface WarOfTheShedsDestination : NavDestination {
    @Stable @Serializable data object Menu : WarOfTheShedsDestination

    @Stable @Serializable data object War : WarOfTheShedsDestination
}
