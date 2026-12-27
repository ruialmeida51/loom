package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_all_meals
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_earlier
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_fill_for_us
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meals_count
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_new_meal
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_next_days
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_plan_ahead
import com.eyther.lumbridge.features.dinner.presentation.components.DinnerDays
import com.eyther.lumbridge.features.dinner.presentation.components.DinnerWeek
import com.eyther.lumbridge.features.dinner.presentation.components.NeedsCard
import com.eyther.lumbridge.features.dinner.presentation.components.TonightCard
import com.eyther.lumbridge.features.dinner.presentation.components.noticeItems
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Tonight on top, the days after it below, and the way to what came before or comes later. Those
 * other days open this page again, a week at a time.
 */
@Composable
fun DinnerScreen(
    viewModel: DinnerScreenViewModelContract,
    onMeal: (mealKey: String) -> Unit,
    onMeals: () -> Unit,
    onAddMeal: () -> Unit,
    onEarlier: () -> Unit,
    onLater: () -> Unit,
    onPlanDay: (day: LocalDate) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
        // The other weeks are about days; a new meal starts on the first page.
        floatingActionButton = if (state.period == DinnerPeriodUi.NEXT) {
            {
                AddFab(
                    modifier = Modifier.testTag("add_meal"),
                    label = stringResource(Res.string.dinner_new_meal),
                    onClick = onAddMeal,
                )
            }
        } else {
            null
        },
    ) {
        if (state.period == DinnerPeriodUi.NEXT) {
            InnerDinnerScreen(
                book = state.book,
                people = state.people,
                userId = state.userId,
                today = state.today,
                tonight = state.tonight,
                tonightMeal = state.tonightMeal,
                days = state.days,
                needs = state.needs,
                hasEmptyDays = state.emptyDays.isNotEmpty(),
                listName = state.list?.name,
                loading = state.loading,
                acting = state.acting,
                loadError = state.loadError,
                actionError = state.actionError,
                onRetry = viewModel::onRefresh,
                onDismissError = viewModel::onDismissError,
                onCook = viewModel::onCookTonight,
                onShuffle = viewModel::onShuffle,
                onAddToList = viewModel::onAddToList,
                onDay = onPlanDay,
                onFill = viewModel::onFillDays,
                onMeal = onMeal,
                onMeals = onMeals,
                onEarlier = onEarlier,
                onLater = onLater,
            )
        } else {
            DinnerWeek(
                book = state.book,
                people = state.people,
                userId = state.userId,
                today = state.today,
                days = state.days,
                needs = state.needs,
                canGoBack = state.canGoBack,
                canGoAhead = state.canGoAhead,
                hasEmptyDays = state.emptyDays.isNotEmpty(),
                listName = state.list?.name,
                loading = state.loading,
                acting = state.acting,
                loadError = state.loadError,
                actionError = state.actionError,
                onRetry = viewModel::onRefresh,
                onDismissError = viewModel::onDismissError,
                onWeek = viewModel::onWeekMoved,
                onAddToList = viewModel::onAddToList,
                onDay = onPlanDay,
                onFill = viewModel::onFillDays,
            )
        }
    }
}

@Composable
private fun InnerDinnerScreen(
    book: DinnerBookDomain,
    people: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    tonight: DinnerDayDomain?,
    tonightMeal: MealDomain?,
    days: ImmutableList<LocalDate>,
    needs: ImmutableList<IngredientDomain>,
    hasEmptyDays: Boolean,
    listName: String?,
    loading: Boolean,
    acting: DinnerActionUi?,
    loadError: TextResource?,
    actionError: TextResource?,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onDay: (day: LocalDate) -> Unit,
    onFill: () -> Unit,
    onMeal: (mealKey: String) -> Unit,
    onMeals: () -> Unit,
    onEarlier: () -> Unit,
    onLater: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dinner_content"),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        noticeItems(
            loadError = loadError,
            actionError = actionError,
            onRetry = onRetry,
            onDismissError = onDismissError,
        )
        if (loading) item(key = "loading") { LoadingRows() }
        // A failed first load has nothing to plan with.
        if (loading || book.meals.isEmpty()) return@LazyColumn
        item(key = "tonight") {
            TonightCard(
                tonight = tonight,
                meal = tonightMeal,
                book = book,
                people = people,
                userId = userId,
                today = today,
                acting = acting,
                onCook = onCook,
                onShuffle = onShuffle,
                onChange = { onDay(today) },
                onMeal = onMeal,
            )
        }
        item(key = "next_days") {
            Column(
                modifier = Modifier.padding(top = LoomSpacing.small),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                NextDaysHeading(hasEmptyDays = hasEmptyDays, acting = acting, onFill = onFill)
                DinnerDays(
                    days = days,
                    book = book,
                    people = people,
                    userId = userId,
                    today = today,
                    onDay = onDay,
                )
            }
        }
        if (needs.isNotEmpty() && listName != null)
            item(key = "needs") {
                NeedsCard(
                    count = needs.size,
                    listName = listName,
                    loading = acting == DinnerActionUi.ADD_TO_LIST,
                    enabled = acting == null,
                    onAdd = { onAddToList(needs) },
                )
            }
        item(key = "more_dinners") {
            MoreDinners(
                mealCount = book.meals.size,
                onLater = onLater,
                onMeals = onMeals,
                onEarlier = onEarlier,
            )
        }
    }
}

@Composable
private fun NextDaysHeading(hasEmptyDays: Boolean, acting: DinnerActionUi?, onFill: () -> Unit) {
    val filling = acting == DinnerActionUi.FILL_DAYS
    Row(verticalAlignment = Alignment.CenterVertically) {
        GroupHeading(
            modifier = Modifier.weight(1f),
            text = stringResource(Res.string.dinner_next_days),
            action = if (hasEmptyDays && !filling) {
                stringResource(Res.string.dinner_fill_for_us)
            } else {
                null
            },
            actionEnabled = acting == null,
            actionTag = "fill_days",
            onAction = onFill,
        )
        if (filling) ActionProgress()
    }
}

@Composable
private fun MoreDinners(
    mealCount: Int,
    onLater: () -> Unit,
    onMeals: () -> Unit,
    onEarlier: () -> Unit,
) {
    GroupedSurface(Modifier.testTag("more_dinners")) {
        NavigationRow(
            modifier = Modifier.testTag("later_dinners"),
            title = stringResource(Res.string.dinner_plan_ahead),
            glyph = Glyph.CALENDAR,
            onClick = onLater,
        )
        LoomDivider()
        NavigationRow(
            modifier = Modifier.testTag("all_meals"),
            title = stringResource(Res.string.dinner_all_meals),
            description = pluralStringResource(
                Res.plurals.dinner_meals_count,
                mealCount,
                mealCount,
            ),
            glyph = Glyph.DOCUMENT,
            onClick = onMeals,
        )
        LoomDivider()
        NavigationRow(
            modifier = Modifier.testTag("earlier_dinners"),
            title = stringResource(Res.string.dinner_earlier),
            glyph = Glyph.CLOCK,
            onClick = onEarlier,
        )
    }
}
