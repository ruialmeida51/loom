package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.checklist_add_item
import com.eyther.lumbridge.features.shopping.generated.resources.item_add
import org.jetbrains.compose.resources.stringResource

/**
 * A stable input row: committing a line keeps this field focused and the keyboard open. Leaving
 * the field with text in it ([onFocusLost]) saves the line too, so Next is never required.
 */
@Composable
fun ShoppingEntryRow(
    value: String,
    enabled: Boolean,
    canSubmit: Boolean,
    onValue: (value: String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleteEmpty: () -> Unit = {},
    onFocusLost: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = ShoppingRowHeight),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(ShoppingHandleWidth))
        // Sits where the checkboxes do, so the text lines up with the items above.
        Box(
            modifier = Modifier.size(ShoppingCheckboxWidth).testTag("shopping_entry_checkbox"),
            contentAlignment = Alignment.Center,
        ) {
            LoomIcon(
                glyph = Glyph.PLUS,
                tint = MaterialTheme.colorScheme.primary,
                decorative = true,
            )
        }
        BasicTextField(
            modifier = Modifier
                .weight(1f)
                .testTag("shopping_inline_input")
                .onFocusChanged { state ->
                    if (focused && !state.isFocused) onFocusLost()
                    focused = state.isFocused
                }
                .onPreviewKeyEvent { event ->
                    when {
                        event.type == KeyEventType.KeyDown &&
                            (event.key == Key.Enter || event.key == Key.NumPadEnter) -> {
                            onSubmit()
                            true
                        }
                        event.type == KeyEventType.KeyDown &&
                            event.key == Key.Backspace &&
                            value.isEmpty() -> {
                            onDeleteEmpty()
                            true
                        }
                        else -> false
                    }
                },
            value = value,
            onValueChange = onValue,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(onNext = { onSubmit() }, onDone = { onSubmit() }),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorationBox = { input ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty())
                            Text(
                                stringResource(Res.string.checklist_add_item),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        input()
                    }
                    if (canSubmit)
                        ShoppingAddButton(
                            label = stringResource(Res.string.item_add),
                            onClick = onSubmit,
                        )
                }
            },
        )
    }
}
