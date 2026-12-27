package com.eyther.lumbridge.core.presentation.components.menu

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import kotlin.String

/** A [MenuRow] for one of a few [choices], with the [selected] one shown and ticked. */
@Composable
fun <T> ChoiceRow(
    title: String,
    choices: List<T>,
    selected: T,
    label: @Composable (choice: T) -> String,
    onSelected: (choice: T) -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    glyph: Glyph? = null,
    description: String? = null,
    enabled: Boolean = true,
) {
    MenuRow(
        modifier = modifier,
        title = title,
        tag = tag,
        value = label(selected),
        description = description,
        glyph = glyph,
        enabled = enabled,
    ) { onDismiss ->
        choices.forEach { choice ->
            LoomMenuItem(
                text = label(choice),
                selected = choice == selected,
                onClick = {
                    onDismiss()
                    onSelected(choice)
                },
            )
        }
    }
}
