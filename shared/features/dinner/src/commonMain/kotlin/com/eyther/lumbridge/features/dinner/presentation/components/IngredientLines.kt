package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AddRow
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderHandle
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.reorderItem
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_add_ingredient
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_amount
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_field_ingredients
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_ingredient
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_remove
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.draft.IngredientDraft
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val AmountFieldWidth = 96.dp
private val RemoveGlyphSize = 20.dp

/** What the meal takes, a line each: dragged by its handle, typed in place, or removed. */
@Composable
internal fun IngredientLines(
    ingredients: ImmutableList<IngredientDraft>,
    reorder: ReorderState,
    canAdd: Boolean,
    enabled: Boolean,
    onAdd: () -> Unit,
    onChange: (ingredient: IngredientDraft) -> Unit,
    onRemove: (id: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    TitledGroup(
        modifier = modifier,
        title = stringResource(Res.string.dinner_field_ingredients),
    ) {
        GroupedSurface {
            reorder.arrange(items = ingredients, id = { it.id.toString() })
                .forEachIndexed { index, line ->
                    key(line.id) {
                        if (index > 0) LoomDivider()
                        IngredientLine(
                            line = line,
                            index = index,
                            reorder = reorder,
                            enabled = enabled,
                            onChange = onChange,
                            onRemove = { onRemove(line.id) },
                        )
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
private fun IngredientLine(
    line: IngredientDraft,
    index: Int,
    reorder: ReorderState,
    enabled: Boolean,
    onChange: (ingredient: IngredientDraft) -> Unit,
    onRemove: () -> Unit,
) {
    val id = line.id.toString()
    val name = line.name.ifBlank { stringResource(Res.string.dinner_ingredient) }
    val removeLabel = stringResource(Res.string.dinner_remove, name)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .reorderItem(state = reorder, id = id, shape = MaterialTheme.shapes.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReorderHandle(
            modifier = Modifier.testTag("reorder_ingredient_$index"),
            state = reorder,
            id = id,
            name = name,
            enabled = enabled,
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
            modifier = Modifier.width(AmountFieldWidth).testTag("ingredient_amount_$index"),
            value = line.amount,
            label = stringResource(Res.string.dinner_amount),
            textAlign = TextAlign.End,
            enabled = enabled,
            onValue = { onChange(line.copy(amount = it)) },
        )
        IconButton(
            modifier = Modifier
                .testTag("remove_ingredient_$index")
                .semantics { contentDescription = removeLabel },
            enabled = enabled,
            onClick = onRemove,
        ) {
            LoomIcon(
                modifier = Modifier.size(RemoveGlyphSize),
                glyph = Glyph.CLOSE,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
    }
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
