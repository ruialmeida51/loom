package com.eyther.lumbridge.features.dinner.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AddRow
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.PickerField
import com.eyther.lumbridge.core.presentation.components.PillRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.rememberActionMenuState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_ingredient
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_amount
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_ingredients
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_meal
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_serves
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_time
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_ingredient
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_ingredient_options
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_minutes_short
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_move_down
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_move_up
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_no_time
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_notes
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_remove
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_save
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_shared
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_who_loves
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_you
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.draft.IngredientDraft
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.PersonChip
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.stringResource

private const val NOTE_LINES = 6

// Enough for a household and its guests; the recipe itself still scales further.
private const val MAX_LISTED_SERVES = 12
private val AmountFieldWidth = 96.dp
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
        onMoveIngredient = viewModel::onIngredientMoved,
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
    onMoveIngredient: (id: Int, by: Int) -> Unit,
    onRemoveIngredient: (id: Int) -> Unit,
    onLovedBy: (memberId: String) -> Unit,
    onNotes: (value: String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    Column(Modifier.fillMaxSize().imePadding().testTag("meal_form_content")) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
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
                    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
                        TimeField(
                            modifier = Modifier.weight(1f),
                            minutes = minutes,
                            enabled = !busy,
                            onMinutes = onMinutes,
                        )
                        ServesField(
                            modifier = Modifier.weight(1f),
                            serves = serves,
                            enabled = !busy,
                            onServes = onServes,
                        )
                    }
                    IngredientLines(
                        ingredients = ingredients,
                        canAdd = canAddIngredient,
                        enabled = !busy,
                        onAdd = onAddIngredient,
                        onChange = onIngredient,
                        onMove = onMoveIngredient,
                        onRemove = onRemoveIngredient,
                    )
                    WhoLovesIt(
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
private fun TimeField(
    minutes: Int?,
    enabled: Boolean,
    onMinutes: (value: Int?) -> Unit,
    modifier: Modifier,
) {
    MenuField(
        modifier = modifier.testTag("meal_time"),
        label = stringResource(Res.string.dinner_field_time),
        glyph = Glyph.CLOCK,
        enabled = enabled,
        options = listOf(null) + TimeChoices,
        selected = minutes,
        text = { choice ->
            if (choice == null) stringResource(Res.string.dinner_no_time)
            else stringResource(Res.string.dinner_minutes_short, choice)
        },
        onSelected = onMinutes,
    )
}

@Composable
private fun ServesField(
    serves: Int,
    enabled: Boolean,
    onServes: (value: Int) -> Unit,
    modifier: Modifier,
) {
    MenuField(
        modifier = modifier.testTag("meal_serves"),
        label = stringResource(Res.string.dinner_field_serves),
        glyph = Glyph.CHEVRON_DOWN,
        enabled = enabled,
        options = (1..MAX_LISTED_SERVES).toList(),
        selected = serves,
        text = { it.toString() },
        onSelected = onServes,
    )
}

@Composable
private fun <T> MenuField(
    label: String,
    glyph: Glyph,
    enabled: Boolean,
    options: List<T>,
    selected: T,
    text: @Composable (option: T) -> String,
    onSelected: (option: T) -> Unit,
    modifier: Modifier,
) {
    val menu = rememberActionMenuState()
    PickerField(
        modifier = modifier,
        label = label,
        value = text(selected),
        glyph = glyph,
        enabled = enabled,
        onClick = menu::show,
        menu = {
            LoomMenu(expanded = menu.expanded, onDismiss = menu::dismiss) {
                options.forEach { option ->
                    LoomMenuItem(
                        text = text(option),
                        selected = option == selected,
                        onClick = {
                            menu.dismiss()
                            onSelected(option)
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun IngredientLines(
    ingredients: ImmutableList<IngredientDraft>,
    canAdd: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    onChange: (ingredient: IngredientDraft) -> Unit,
    onMove: (id: Int, by: Int) -> Unit,
    onRemove: (id: Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupHeading(text = stringResource(Res.string.dinner_field_ingredients))
        GroupedSurface {
            ingredients.forEachIndexed { index, line ->
                key(line.id) {
                    if (index > 0) LoomDivider()
                    Row(
                        modifier = Modifier.padding(end = LoomSpacing.content),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LineMenu(
                            name = line.name,
                            first = index == 0,
                            last = index == ingredients.lastIndex,
                            enabled = enabled,
                            onMove = { by -> onMove(line.id, by) },
                            onRemove = { onRemove(line.id) },
                        )
                        LineField(
                            modifier = Modifier.weight(1f).testTag("ingredient_name_$index"),
                            value = line.name,
                            label = stringResource(Res.string.dinner_ingredient),
                            textAlign = TextAlign.Start,
                            enabled = enabled,
                            onValue = { onChange(line.copy(name = it)) },
                        )
                        LineField(
                            modifier = Modifier
                                .width(AmountFieldWidth)
                                .testTag("ingredient_amount_$index"),
                            value = line.amount,
                            label = stringResource(Res.string.dinner_amount),
                            textAlign = TextAlign.End,
                            enabled = enabled,
                            onValue = { onChange(line.copy(amount = it)) },
                        )
                    }
                }
            }
            if (canAdd) {
                if (ingredients.isNotEmpty()) LoomDivider()
                AddRow(
                    modifier = Modifier.testTag("add_ingredient"),
                    title = stringResource(Res.string.dinner_add_ingredient),
                    enabled = enabled,
                    onClick = onAdd,
                )
            }
        }
    }
}

@Composable
private fun LineMenu(
    name: String,
    first: Boolean,
    last: Boolean,
    enabled: Boolean,
    onMove: (by: Int) -> Unit,
    onRemove: () -> Unit,
) {
    ActionMenu(
        contentDescription = stringResource(Res.string.dinner_ingredient_options, name),
        items = listOf(
            ActionMenuItem(
                text = TextResource.Resource(Res.string.dinner_move_up),
                enabled = enabled && !first,
                onClick = { onMove(-1) },
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.dinner_move_down),
                enabled = enabled && !last,
                onClick = { onMove(1) },
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.dinner_remove),
                enabled = enabled,
                destructive = true,
                onClick = onRemove,
            ),
        ),
    )
}

/** A field with no box of its own, so a line of ingredients reads like a list. */
@Composable
private fun LineField(
    value: String,
    label: String,
    textAlign: TextAlign,
    enabled: Boolean,
    onValue: (value: String) -> Unit,
    modifier: Modifier,
) {
    val style = MaterialTheme.typography.bodyLarge.copy(textAlign = textAlign)
    BasicTextField(
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = label },
        value = value,
        onValueChange = onValue,
        enabled = enabled,
        singleLine = true,
        textStyle = style.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next,
        ),
        decorationBox = { field ->
            Box(
                contentAlignment = if (textAlign == TextAlign.End) Alignment.CenterEnd
                else Alignment.CenterStart,
            ) {
                if (value.isEmpty())
                    Text(
                        text = label,
                        style = style,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                    )
                field()
            }
        },
    )
}

@Composable
private fun WhoLovesIt(
    members: ImmutableList<MemberDomain>,
    userId: String,
    lovedBy: ImmutableSet<String>,
    enabled: Boolean,
    onToggle: (memberId: String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupHeading(text = stringResource(Res.string.dinner_who_loves))
        PillRow {
            members.forEach { member ->
                PersonChip(
                    modifier = Modifier.testTag("loves_${member.name}"),
                    name = if (member.id == userId) stringResource(Res.string.dinner_you)
                    else member.name,
                    member = member,
                    selected = member.id in lovedBy,
                    role = Role.Checkbox,
                    enabled = enabled,
                    onClick = { onToggle(member.id) },
                )
            }
        }
    }
}
