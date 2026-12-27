package com.eyther.lumbridge.features.savings.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.savings.domain.model.SavingsGoalDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_counting_note
import com.eyther.lumbridge.features.savings.generated.resources.savings_empty_text
import com.eyther.lumbridge.features.savings.generated.resources.savings_empty_title
import com.eyther.lumbridge.features.savings.generated.resources.savings_new_goal
import com.eyther.lumbridge.features.savings.generated.resources.savings_reached
import com.eyther.lumbridge.features.savings.generated.resources.savings_reached_on
import com.eyther.lumbridge.features.savings.generated.resources.ui_try_again
import com.eyther.lumbridge.features.savings.presentation.components.GoalRow
import com.eyther.lumbridge.features.savings.presentation.components.LeadingGoalCard
import com.eyther.lumbridge.features.savings.presentation.mapper.monthInYearText
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** What the home is saving for. */
@Composable
fun SavingsScreen(
    viewModel: SavingsScreenViewModelContract,
    onGoal: (goalId: String) -> Unit,
    onAddGoal: () -> Unit,
    onAddMoney: (goalId: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        floatingActionButton = {
            AddFab(
                modifier = Modifier.testTag("add_goal"),
                label = stringResource(Res.string.savings_new_goal),
                onClick = onAddGoal,
            )
        },
    ) {
        InnerSavingsScreen(
            goingOn = state.goingOn,
            reached = state.reached,
            currency = state.currency,
            today = state.today,
            peopleCount = state.peopleCount,
            loading = state.loading,
            error = state.loadError,
            onRetry = viewModel::onRefresh,
            onGoal = onGoal,
            onAddMoney = onAddMoney,
        )
    }
}

@Composable
private fun InnerSavingsScreen(
    goingOn: ImmutableList<SavingsGoalDomain>,
    reached: ImmutableList<SavingsGoalDomain>,
    currency: String,
    today: LocalDate,
    peopleCount: Int,
    loading: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
    onGoal: (goalId: String) -> Unit,
    onAddMoney: (goalId: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("savings_content"),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    retryText = stringResource(Res.string.ui_try_again),
                )
            }
        }
        if (loading) {
            item(key = "loading") { LoadingRows() }
            return@LazyColumn
        }
        if (goingOn.isEmpty() && reached.isEmpty()) {
            if (error == null)
                item(key = "empty") {
                    DrawnEmptyState(
                        drawing = LoomDrawing.JAR,
                        tone = LoomTone.MINT,
                        title = stringResource(Res.string.savings_empty_title),
                        description = stringResource(Res.string.savings_empty_text),
                    )
                }
            return@LazyColumn
        }
        goingOn.firstOrNull()?.let { goal ->
            item(key = "leading") {
                LeadingGoalCard(
                    goal = goal,
                    currency = currency,
                    today = today,
                    peopleCount = peopleCount,
                    onOpen = { onGoal(goal.id) },
                    onAdd = { onAddMoney(goal.id) },
                )
            }
        }
        if (goingOn.size > 1)
            item(key = "others") {
                GroupedSurface {
                    goingOn.drop(1).forEachIndexed { index, goal ->
                        if (index > 0) LoomDivider()
                        GoalRow(goal = goal, currency = currency, onOpen = { onGoal(goal.id) })
                    }
                }
            }
        if (reached.isNotEmpty())
            item(key = "reached") {
                ReachedGoals(
                    goals = reached,
                    currency = currency,
                    today = today,
                    onGoal = onGoal,
                )
            }
        item(key = "note") {
            QuietNote(
                glyph = Glyph.MONEY,
                text = stringResource(Res.string.savings_counting_note),
            )
        }
    }
}

@Composable
private fun ReachedGoals(
    goals: ImmutableList<SavingsGoalDomain>,
    currency: String,
    today: LocalDate,
    onGoal: (goalId: String) -> Unit,
) {
    TitledGroup(
        modifier = Modifier.padding(top = LoomSpacing.small),
        title = stringResource(Res.string.savings_reached),
    ) {
        GroupedSurface {
            goals.forEachIndexed { index, goal ->
                if (index > 0) LoomDivider()
                NavigationRow(
                    modifier = Modifier.testTag("goal_${goal.name}"),
                    title = goal.name,
                    description = goal.reachedOn?.let { day ->
                        stringResource(
                            Res.string.savings_reached_on,
                            goal.savedMinor.toMoney(currency = currency).formattedShort(),
                            monthInYearText(date = day, today = today),
                        )
                    },
                    glyph = Glyph.CHECK,
                    glyphTone = LoomTone.MINT,
                    onClick = { onGoal(goal.id) },
                )
            }
        }
    }
}
