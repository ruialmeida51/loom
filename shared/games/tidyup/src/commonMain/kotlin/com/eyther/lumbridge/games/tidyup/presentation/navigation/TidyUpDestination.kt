package com.eyther.lumbridge.games.tidyup.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface TidyUpDestination : NavDestination {
    @Stable @Serializable data object Front : TidyUpDestination

    @Stable @Serializable data object Cupboard : TidyUpDestination

    @Stable @Serializable data object Finds : TidyUpDestination
}
