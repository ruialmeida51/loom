package com.eyther.lumbridge.app.navigation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface WishlistsDestination : NavDestination {
    @Stable @Serializable data object Overview : WishlistsDestination

    @Stable @Serializable data object Mine : WishlistsDestination

    @Stable @Serializable data class Person(val memberId: String) : WishlistsDestination

    @Stable @Serializable data class Wish(val wishId: String) : WishlistsDestination

    @Stable @Serializable data class Ideas(val memberId: String) : WishlistsDestination
}
