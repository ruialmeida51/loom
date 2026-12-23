package com.eyther.lumbridge.games.buttonbox.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface ButtonBoxDestination : NavDestination {
    @Stable @Serializable data object SewingBox : ButtonBoxDestination

    @Stable @Serializable data class Drawer(val bottomless: Boolean) : ButtonBoxDestination
}
