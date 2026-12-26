package com.eyther.lumbridge.app.navigation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface DinnerDestination : NavDestination {
    @Stable @Serializable data object Overview : DinnerDestination

    @Stable @Serializable data object Earlier : DinnerDestination

    @Stable @Serializable data object Later : DinnerDestination

    @Stable @Serializable data object Meals : DinnerDestination

    @Stable @Serializable data class Meal(val mealKey: String) : DinnerDestination

    /** @param mealKey Null for a new meal. */
    @Stable @Serializable data class MealForm(val mealKey: String?) : DinnerDestination
}
