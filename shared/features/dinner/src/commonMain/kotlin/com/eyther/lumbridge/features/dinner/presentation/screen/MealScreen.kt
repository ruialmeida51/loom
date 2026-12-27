package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_to
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_fewer
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_for
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_freezes
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_gone
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_ingredients
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_last_by
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_last_by_you
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_last_on
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_minutes_short
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_more
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_notes
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_plan_it
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_times_cooked
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_vegetarian
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import com.eyther.lumbridge.features.dinner.presentation.components.IngredientRows
import com.eyther.lumbridge.features.dinner.presentation.components.MealPicture
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val MealPictureHeight = 150.dp

/** One meal: what it takes for how many, the notes, and when it was last on the table. */
@Composable
fun MealScreen(
    viewModel: MealScreenViewModelContract,
    onPlan: (meal: MealDomain) -> Unit,
    onDeleted: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(
        redirectTo = state.redirectTo,
        onDeleted = onDeleted,
        onHandled = viewModel::onNavigationHandled,
    )
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
    ) {
        InnerMealScreen(
            meal = state.meal,
            ingredients = state.ingredients,
            needed = state.needed,
            servings = state.servings,
            cooked = state.cooked,
            members = state.members,
            userId = state.userId,
            today = state.today,
            listName = state.list?.name,
            loading = state.loading,
            acting = state.acting,
            loadError = state.loadError,
            error = state.actionError,
            onRetry = viewModel::onRefresh,
            onServings = viewModel::onServingsChanged,
            onToggle = viewModel::onIngredientToggled,
            onAddToList = viewModel::onAddToList,
            onPlan = { state.meal?.let(onPlan) },
            onDismissError = viewModel::onDismissError,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_meal",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    onDeleted: () -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        when (redirectTo) {
            is RedirectTo.Deleted -> {
                onDeleted()
                onHandled()
            }
            null -> Unit
        }
    }
}

@Composable
private fun InnerMealScreen(
    meal: MealDomain?,
    ingredients: ImmutableList<IngredientUi>,
    needed: ImmutableList<IngredientDomain>,
    servings: Int,
    cooked: ImmutableList<DinnerDayDomain>,
    members: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
    listName: String?,
    loading: Boolean,
    acting: DinnerActionUi?,
    loadError: TextResource?,
    error: TextResource?,
    onRetry: () -> Unit,
    onServings: (servings: Int) -> Unit,
    onToggle: (ingredient: IngredientDomain, atHome: Boolean) -> Unit,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onPlan: () -> Unit,
    onDismissError: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).testTag("meal_content"),
            contentPadding = PaddingValues(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            loadError?.let { message ->
                item(key = "load_error") {
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
                }
            }
            if (meal == null) {
                item(key = "missing") {
                    when {
                        loading -> LoadingRows()
                        // It may well be there; the notice above says why it isn't shown.
                        loadError != null -> Unit
                        else ->
                            Text(
                                text = stringResource(Res.string.dinner_gone),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                    }
                }
                return@LazyColumn
            }
            item(key = "picture") {
                MealPicture(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(MealPictureHeight)
                        .clip(MaterialTheme.shapes.large),
                    mealKey = meal.key,
                )
            }
            if (meal.minutes != null || meal.tags.isNotEmpty())
                item(key = "facts") {
                    MealFacts(minutes = meal.minutes, tags = meal.tags.toImmutableList())
                }
            error?.let { message ->
                item(key = "error") { ErrorNotice(message = message, onDismiss = onDismissError) }
            }
            if (ingredients.isNotEmpty())
                item(key = "ingredients") {
                    Column {
                        IngredientsHeading(servings = servings, onServings = onServings)
                        IngredientRows(ingredients = ingredients, onToggle = onToggle)
                    }
                }
            if (meal.notes.isNotEmpty())
                item(key = "notes") {
                    TitledGroup(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        title = stringResource(Res.string.dinner_notes),
                    ) {
                        LoomCard {
                            Text(text = meal.notes, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            if (cooked.isNotEmpty())
                item(key = "cooked") {
                    QuietNote(
                        glyph = Glyph.REPEAT,
                        text = cookedText(
                            cooked = cooked,
                            members = members,
                            userId = userId,
                            today = today,
                        ),
                    )
                }
        }
        if (meal != null)
            MealActions(
                needed = needed,
                listName = listName,
                acting = acting,
                onAddToList = onAddToList,
                onPlan = onPlan,
            )
    }
}

@Composable
private fun MealActions(
    needed: ImmutableList<IngredientDomain>,
    listName: String?,
    acting: DinnerActionUi?,
    onAddToList: (ingredients: List<IngredientDomain>) -> Unit,
    onPlan: () -> Unit,
) {
    val plan = stringResource(Res.string.dinner_plan_it)
    Row(
        modifier = Modifier.padding(
            horizontal = LoomSpacing.content,
            vertical = LoomSpacing.medium,
        ),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        if (needed.isEmpty() || listName == null)
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("plan_meal"),
                text = plan,
                enabled = acting == null,
                onClick = onPlan,
            )
        else {
            LoomButton(
                modifier = Modifier.weight(1f).testTag("add_meal_needs"),
                text = stringResource(Res.string.dinner_add_to, needed.size, listName),
                loading = acting == DinnerActionUi.ADD_TO_LIST,
                enabled = acting == null,
                onClick = { onAddToList(needed) },
            )
            LoomTonalButton(
                modifier = Modifier.testTag("plan_meal"),
                text = plan,
                enabled = acting == null,
                onClick = onPlan,
            )
        }
    }
}

@Composable
private fun MealFacts(minutes: Int?, tags: ImmutableList<MealTagDomain>) {
    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        minutes?.let {
            FactPill(text = stringResource(Res.string.dinner_minutes_short, it), timed = true)
        }
        tags.forEach { tag ->
            FactPill(
                text = stringResource(
                    when (tag) {
                        MealTagDomain.VEGETARIAN -> Res.string.dinner_vegetarian
                        MealTagDomain.FREEZES -> Res.string.dinner_freezes
                    },
                ),
            )
        }
    }
}

@Composable
private fun FactPill(text: String, timed: Boolean = false) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier.padding(
                horizontal = LoomSpacing.medium,
                vertical = LoomSpacing.small,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            if (timed)
                LoomIcon(
                    modifier = Modifier.size(16.dp),
                    glyph = Glyph.CLOCK,
                    decorative = true,
                )
            Text(text = text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/** Its two buttons bring the room above and below the heading with them. */
@Composable
private fun IngredientsHeading(servings: Int, onServings: (servings: Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GroupHeading(
            modifier = Modifier.weight(1f),
            text = stringResource(Res.string.dinner_ingredients),
        )
        HeadingAction(
            modifier = Modifier.testTag("fewer_servings"),
            glyph = Glyph.MINUS,
            label = stringResource(Res.string.dinner_fewer),
            enabled = servings > 1,
            onClick = { onServings(servings - 1) },
        )
        Text(
            text = stringResource(Res.string.dinner_for, servings),
            style = MaterialTheme.typography.titleSmall,
        )
        HeadingAction(
            modifier = Modifier.testTag("more_servings"),
            glyph = Glyph.PLUS,
            label = stringResource(Res.string.dinner_more),
            enabled = servings < MealDomain.MAX_SERVES,
            onClick = { onServings(servings + 1) },
        )
    }
}

@Composable
private fun cookedText(
    cooked: ImmutableList<DinnerDayDomain>,
    members: ImmutableList<MemberDomain>,
    userId: String,
    today: LocalDate,
): String {
    val last = cooked.first()
    val day = dayText(day = last.day, today = today)
    val cook = members.firstOrNull { it.id == last.cookId }
    val times = pluralStringResource(Res.plurals.dinner_times_cooked, cooked.size, cooked.size)
    val latest = when {
        last.cookId == userId -> stringResource(Res.string.dinner_last_by_you, day)
        cook != null -> stringResource(Res.string.dinner_last_by, day, cook.name)
        else -> stringResource(Res.string.dinner_last_on, day)
    }
    return "$times, $latest"
}
