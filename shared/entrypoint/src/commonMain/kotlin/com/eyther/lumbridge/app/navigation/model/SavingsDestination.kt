package com.eyther.lumbridge.app.navigation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.navigation.model.NavDestination
import kotlinx.serialization.Serializable

@Stable
@Serializable
internal sealed interface SavingsDestination : NavDestination {
    @Stable @Serializable data object Goals : SavingsDestination

    @Stable @Serializable data class Goal(val goalId: String) : SavingsDestination

    /** @param goalId Null for a new goal. */
    @Stable @Serializable data class GoalForm(val goalId: String?) : SavingsDestination

    @Stable
    @Serializable
    data class EntryForm(val goalId: String, val takingOut: Boolean) : SavingsDestination
}
