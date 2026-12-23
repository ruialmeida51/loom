package com.eyther.lumbridge.games.quietcolours.presentation.navigation

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface QuietColoursDestination : NavDestination {
    @Stable @Serializable data object Gallery : QuietColoursDestination

    @Stable @Serializable data object Patterns : QuietColoursDestination

    @Stable @Serializable data class Painting(val pictureId: String) : QuietColoursDestination
}
