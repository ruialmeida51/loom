package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_cancel
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete_entry_message
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete_entry_title
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete_goal_message
import com.eyther.lumbridge.features.savings.generated.resources.savings_delete_goal_title
import com.eyther.lumbridge.features.savings.presentation.model.SavingsDeletionUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

data class SavingsGoalState(
    val userId: String,
    val currency: String,
    val today: LocalDate,
    val goal: SavingsGoalDomain? = null,
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val openEntryId: String? = null,
    val deleting: SavingsDeletionUi? = null,
    val redirectTo: SavingsGoalScreenViewModelContract.RedirectTo? = null,
    val loadError: TextResource? = null,
    val deleteError: TextResource? = null,
    val scheduleError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    // One that somebody else deletes meanwhile closes by itself.
    val openEntry: SavingsEntryDomain? = goal?.entries?.firstOrNull { it.id == openEntryId }
    val deleteConfirmation: DestructiveConfirmationUi? = confirmation()

    private fun confirmation(): DestructiveConfirmationUi? =
        when (deleting) {
            is SavingsDeletionUi.Goal -> confirmationUi(
                title = Res.string.savings_delete_goal_title,
                message = Res.string.savings_delete_goal_message,
                args = listOf(deleting.goal.name),
            )
            is SavingsDeletionUi.Entry -> confirmationUi(
                title = Res.string.savings_delete_entry_title,
                message = Res.string.savings_delete_entry_message,
                args = listOf(
                    deleting.entry.amountMinor.toMoney(currency = currency).formattedMagnitude(),
                    goal?.name.orEmpty(),
                ),
            )
            null -> null
        }

    private fun confirmationUi(title: StringResource, message: StringResource, args: List<Any>) =
        DestructiveConfirmationUi(
            title = TextResource.Resource(title),
            message = TextResource.Resource(message, args = args),
            confirmText = TextResource.Resource(Res.string.savings_delete),
            cancelText = TextResource.Resource(Res.string.savings_cancel),
        )
}
