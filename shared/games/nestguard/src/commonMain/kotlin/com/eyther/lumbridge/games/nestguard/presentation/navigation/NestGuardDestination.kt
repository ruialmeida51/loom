package com.eyther.lumbridge.games.nestguard.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface NestGuardDestination : NavDestination {
    @Stable @Serializable data object Rooms : NestGuardDestination

    @Stable @Serializable data object Battle : NestGuardDestination

    @Stable @Serializable data object Upgrades : NestGuardDestination
}
