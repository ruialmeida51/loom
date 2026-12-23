package com.eyther.lumbridge.games.catrunner.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface CatRunnerDestination : NavDestination {
    @Stable @Serializable data object Front : CatRunnerDestination

    @Stable @Serializable data object Run : CatRunnerDestination

    @Stable @Serializable data object Disguises : CatRunnerDestination

    @Stable @Serializable data object Charges : CatRunnerDestination
}
