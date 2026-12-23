package com.eyther.lumbridge.games.nestguard.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface NestGuardDestination : NavDestination {
    @Stable @Serializable data object House : NestGuardDestination

    @Stable @Serializable data object Battle : NestGuardDestination

    @Stable
    @Serializable
    data class Heroes(val hero: HeroDomain, val onTricks: Boolean) : NestGuardDestination
}
