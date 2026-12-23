package com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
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
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

data class SavingsState(
    val userId: String,
    val currency: String,
    val today: LocalDate,
    val goals: ImmutableList<SavingsGoalDomain> = persistentListOf(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val deletingGoal: SavingsGoalDomain? = null,
    val deletingEntry: SavingsEntryDomain? = null,
    val loadError: TextResource? = null,
    val deleteError: TextResource? = null,
    val scheduleError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val goingOn: ImmutableList<SavingsGoalDomain> = goals.filterNot { it.reached }.toImmutableList()
    val reached: ImmutableList<SavingsGoalDomain> = goals.filter { it.reached }.toImmutableList()
    val peopleCount: Int = members.count { it.active }
    val deleteConfirmation: DestructiveConfirmationUi? = confirmation()

    fun goal(id: String): SavingsGoalDomain? = goals.firstOrNull { it.id == id }

    private fun confirmation(): DestructiveConfirmationUi? {
        val goal = deletingGoal
        val entry = deletingEntry
        return when {
            goal != null -> confirmationUi(
                title = Res.string.savings_delete_goal_title,
                message = Res.string.savings_delete_goal_message,
                args = listOf(goal.name),
            )
            entry != null -> confirmationUi(
                title = Res.string.savings_delete_entry_title,
                message = Res.string.savings_delete_entry_message,
                args = listOf(
                    MoneyDomain(minorUnits = entry.amountMinor, currency = currency)
                        .formattedMagnitude(),
                    goal(entry.goalId)?.name.orEmpty(),
                ),
            )
            else -> null
        }
    }

    private fun confirmationUi(title: StringResource, message: StringResource, args: List<Any>) =
        DestructiveConfirmationUi(
            title = TextResource.Resource(title),
            message = TextResource.Resource(message, args = args),
            confirmText = TextResource.Resource(Res.string.savings_delete),
            cancelText = TextResource.Resource(Res.string.savings_cancel),
        )
}
