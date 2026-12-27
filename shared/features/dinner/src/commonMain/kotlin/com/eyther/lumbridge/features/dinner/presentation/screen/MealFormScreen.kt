package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.components.reorder.rememberReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.reorderScroll
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_meal
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_serves
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_time
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_minutes_short
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_no_time
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_notes
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_save
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_shared
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import com.eyther.lumbridge.features.dinner.presentation.components.IngredientLines
import com.eyther.lumbridge.features.dinner.presentation.components.LovedByRows
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.draft.IngredientDraft
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.stringResource

private const val NOTE_LINES = 6

// Enough for a household and its guests; the recipe itself still scales further.
private const val MAX_LISTED_SERVES = 12
private val TimeChoices = listOf(10, 15, 20, 25, 30, 40, 45, 60, 75, 90, 120, 180, 240)

/** Adds a meal of the home's own, or changes one. */
@Composable
fun MealFormScreen(viewModel: MealFormScreenViewModelContract, onSaved: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunchedEffect(state.redirectTo) {
        when (state.redirectTo) {
            is MealFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved()
            }
            null -> Unit
        }
    }
    InnerMealFormScreen(
        ready = state.meal != null,
        name = state.name,
        minutes = state.minutes,
        serves = state.serves,
        ingredients = state.ingredients,
        canAddIngredient = state.canAddIngredient,
        members = state.members,
        userId = state.userId,
        lovedBy = state.lovedBy,
        notes = state.notes,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave,
        error = state.error,
        notice = state.notice,
        onName = viewModel::onNameChanged,
        onMinutes = viewModel::onMinutesChanged,
        onServes = viewModel::onServesChanged,
        onAddIngredient = viewModel::onAddIngredient,
        onIngredient = viewModel::onIngredientChanged,
        onReorderIngredients = viewModel::onIngredientsReordered,
        onRemoveIngredient = viewModel::onRemoveIngredient,
        onLovedBy = viewModel::onLovedByToggled,
        onNotes = viewModel::onNotesChanged,
        onSave = viewModel::onSave,
        onRetry = viewModel::onRetry,
        onDismissError = viewModel::onDismissError,
    )
}

@Composable
private fun InnerMealFormScreen(
    ready: Boolean,
    name: String,
    minutes: Int?,
    serves: Int,
    ingredients: ImmutableList<IngredientDraft>,
    canAddIngredient: Boolean,
    members: ImmutableList<MemberDomain>,
    userId: String,
    lovedBy: ImmutableSet<String>,
    notes: String,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onName: (value: String) -> Unit,
    onMinutes: (value: Int?) -> Unit,
    onServes: (value: Int) -> Unit,
    onAddIngredient: () -> Unit,
    onIngredient: (ingredient: IngredientDraft) -> Unit,
    onReorderIngredients: (ids: List<Int>) -> Unit,
    onRemoveIngredient: (id: Int) -> Unit,
    onLovedBy: (memberId: String) -> Unit,
    onNotes: (value: String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    val reorder = rememberReorderState(
        ids = remember(ingredients) { ingredients.map { it.id.toString() } },
        orientation = Orientation.Vertical,
        onReorder = { ids -> onReorderIngredients(ids.map { it.toInt() }) },
    )
    Column(Modifier.fillMaxSize().imePadding().testTag("meal_form_content")) {
        Column(
            modifier = Modifier
                .weight(1f)
                .reorderScroll(reorder)
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            when {
                loading -> LoadingForm()
                ready -> {
                    LabelledTextField(
                        modifier = Modifier.testTag("meal_name"),
                        label = stringResource(Res.string.dinner_field_meal),
                        value = name,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                        ),
                        onValueChange = onName,
                    )
                    GroupedSurface {
                        TimeRow(minutes = minutes, enabled = !busy, onMinutes = onMinutes)
                        LoomDivider()
                        ServesRow(serves = serves, enabled = !busy, onServes = onServes)
                    }
                    IngredientLines(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        ingredients = ingredients,
                        reorder = reorder,
                        canAdd = canAddIngredient,
                        enabled = !busy,
                        onAdd = onAddIngredient,
                        onChange = onIngredient,
                        onRemove = onRemoveIngredient,
                    )
                    LovedByRows(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        members = members,
                        userId = userId,
                        lovedBy = lovedBy,
                        enabled = !busy,
                        onToggle = onLovedBy,
                    )
                    LabelledTextField(
                        modifier = Modifier.testTag("meal_notes"),
                        label = stringResource(Res.string.dinner_notes),
                        value = notes,
                        enabled = !busy,
                        maxLines = NOTE_LINES,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                        ),
                        onValueChange = onNotes,
                    )
                    QuietNote(
                        glyph = Glyph.HOUSEHOLD,
                        text = stringResource(Res.string.dinner_shared),
                    )
                }
            }
            notice?.let { DraftNotice(message = it) }
            error?.let { message ->
                if (ready) ErrorNotice(message = message, onDismiss = onDismissError)
                else
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
            }
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .testTag("save_meal"),
            text = stringResource(Res.string.dinner_save),
            enabled = canSave,
            loading = busy,
            onClick = onSave,
        )
    }
}

@Composable
private fun TimeRow(minutes: Int?, enabled: Boolean, onMinutes: (value: Int?) -> Unit) {
    ChoiceRow(
        title = stringResource(Res.string.dinner_field_time),
        tag = "meal_time",
        glyph = Glyph.CLOCK,
        choices = listOf(null) + TimeChoices,
        selected = minutes,
        label = { choice ->
            if (choice == null) stringResource(Res.string.dinner_no_time)
            else stringResource(Res.string.dinner_minutes_short, choice)
        },
        enabled = enabled,
        onSelected = onMinutes,
    )
}

@Composable
private fun ServesRow(serves: Int, enabled: Boolean, onServes: (value: Int) -> Unit) {
    ChoiceRow(
        title = stringResource(Res.string.dinner_field_serves),
        tag = "meal_serves",
        glyph = Glyph.HOUSEHOLD,
        choices = (1..MAX_LISTED_SERVES).toList(),
        selected = serves,
        label = { choice -> choice.toString() },
        enabled = enabled,
        onSelected = onServes,
    )
}
