package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_new_meal
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import com.eyther.lumbridge.features.dinner.presentation.mapper.mealSummaryText
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealsScreenViewModelContract
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

/** Every meal the home can pick from. */
@Composable
fun MealsScreen(
    viewModel: MealsScreenViewModelContract,
    onMeal: (mealKey: String) -> Unit,
    onAddMeal: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        floatingActionButton = {
            AddFab(
                modifier = Modifier.testTag("add_meal"),
                label = stringResource(Res.string.dinner_new_meal),
                onClick = onAddMeal,
            )
        },
    ) {
        InnerMealsScreen(
            book = state.book,
            today = state.today,
            loading = state.loading,
            loadError = state.loadError,
            onRetry = viewModel::onRefresh,
            onMeal = onMeal,
        )
    }
}

@Composable
private fun InnerMealsScreen(
    book: DinnerBookDomain,
    today: LocalDate,
    loading: Boolean,
    loadError: TextResource?,
    onRetry: () -> Unit,
    onMeal: (mealKey: String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("meals_content"),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
    ) {
        loadError?.let { message ->
            item(key = "load_error") {
                Column(Modifier.padding(bottom = LoomSpacing.content)) {
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
                }
            }
        }
        if (loading) item(key = "loading") { LoadingRows() }
        itemsIndexed(items = book.meals, key = { _, meal -> meal.key }) { index, meal ->
            NavigationRow(
                modifier = Modifier
                    .cardSegment(first = index == 0, last = index == book.meals.lastIndex)
                    .testTag("meal_${meal.name}"),
                title = meal.name,
                description = mealSummaryText(meal = meal, book = book, today = today),
                onClick = { onMeal(meal.key) },
            )
        }
    }
}
