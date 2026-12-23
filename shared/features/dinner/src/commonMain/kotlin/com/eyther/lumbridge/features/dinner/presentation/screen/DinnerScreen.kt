package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_this_week
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_tonight
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import com.eyther.lumbridge.features.dinner.presentation.components.tonightItems
import com.eyther.lumbridge.features.dinner.presentation.components.weekItems
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private const val TONIGHT_TAB = 0
private const val WEEK_TAB = 1

@Composable
fun DinnerScreen(
    viewModel: DinnerScreenViewModelContract,
    onMeal: (mealKey: String) -> Unit,
    onMeals: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
    ) {
        InnerDinnerScreen(
            book = state.book,
            people = state.people,
            userId = state.userId,
            today = state.today,
            tonight = state.tonight,
            tonightMeal = state.tonightMeal,
            tonightIngredients = state.tonightMeal
                ?.let { state.ingredients(meal = it) }
                ?: persistentListOf(),
            week = state.week,
            weekNeeds = state.weekNeeds,
            hasEmptyDays = state.emptyDays.isNotEmpty(),
            listName = state.list?.name,
            loading = state.loading,
            busy = state.busy,
            loadError = state.loadError,
            actionError = state.actionError,
            onRetry = viewModel::onRefresh,
            onDismissError = viewModel::onDismissError,
            onCook = viewModel::onCookTonight,
            onShuffle = viewModel::onShuffle,
            onToggle = viewModel::onIngredientToggled,
            onAddToList = viewModel::onAddToList,
            onWeek = viewModel::onWeekMoved,
            onDay = viewModel::onPlanDay,
            onFill = viewModel::onFillWeek,
            onMeal = onMeal,
            onMeals = onMeals,
        )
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
    tonightIngredients: ImmutableList<IngredientUi>,
    week: ImmutableList<LocalDate>,
    weekNeeds: ImmutableList<IngredientDomain>,
    hasEmptyDays: Boolean,
    listName: String?,
    loading: Boolean,
    busy: Boolean,
    loadError: TextResource?,
    actionError: TextResource?,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onCook: () -> Unit,
    onShuffle: () -> Unit,
    onToggle: (ingredient: IngredientDomain, atHome: Boolean) -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onWeek: (weeks: Int) -> Unit,
    onDay: (day: LocalDate) -> Unit,
    onFill: () -> Unit,
    onMeal: (mealKey: String) -> Unit,
    onMeals: () -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(TONIGHT_TAB) }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dinner_content"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        item(key = "tabs") {
            SegmentedTabs(
                tabs = listOf(
                    SegmentedTab(
                        label = stringResource(Res.string.dinner_tonight),
                        tag = "tab_tonight",
                    ),
                    SegmentedTab(
                        label = stringResource(Res.string.dinner_this_week),
                        tag = "tab_week",
                    ),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        }
        loadError?.let { message ->
            item(key = "load_error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    retryText = stringResource(Res.string.ui_try_again),
                )
            }
        }
        actionError?.let { message ->
            item(key = "action_error") {
                ErrorNotice(message = message, onDismiss = onDismissError)
            }
        }
        when {
            loading -> item(key = "loading") { LoadingRows() }
            // A failed first load has nothing to plan with.
            book.meals.isEmpty() -> Unit
            tab == WEEK_TAB ->
                weekItems(
                    week = week,
                    book = book,
                    people = people,
                    userId = userId,
                    today = today,
                    needs = weekNeeds,
                    hasEmptyDays = hasEmptyDays,
                    listName = listName,
                    busy = busy,
                    onWeek = onWeek,
                    onDay = onDay,
                    onAddToList = onAddToList,
                    onFill = onFill,
                    onMeals = onMeals,
                )
            else ->
                tonightItems(
                    tonight = tonight,
                    meal = tonightMeal,
                    ingredients = tonightIngredients,
                    book = book,
                    people = people,
                    userId = userId,
                    today = today,
                    listName = listName,
                    busy = busy,
                    onCook = onCook,
                    onShuffle = onShuffle,
                    onChange = { onDay(today) },
                    onMeal = onMeal,
                    onToggle = onToggle,
                    onAddToList = onAddToList,
                )
        }
    }
}
