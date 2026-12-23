package com.eyther.lumbridge.features.savings.presentation.model

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain

/** What is waiting for a yes before it goes. */
@Stable
sealed interface SavingsDeletionUi {
    @Stable
    data class Goal(val goal: SavingsGoalDomain) : SavingsDeletionUi

    @Stable
    data class Entry(val entry: SavingsEntryDomain) : SavingsDeletionUi
}
