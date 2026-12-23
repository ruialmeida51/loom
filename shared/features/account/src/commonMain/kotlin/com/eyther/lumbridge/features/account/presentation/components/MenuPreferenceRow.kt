package com.eyther.lumbridge.features.account.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem

/**
 * A preference picked from a short menu, showing the current choice. Only the menu's expansion is
 * transient; the selected value remains ViewModel-owned. Tags are `<tag>_preference`,
 * `<tag>_menu_anchor` and `<tag>_menu`.
 */
@Composable
internal fun <T> MenuPreferenceRow(
    title: String,
    glyph: Glyph,
    choices: List<T>,
    selected: T,
    label: @Composable (value: T) -> String,
    enabled: Boolean,
    onSelected: (value: T) -> Unit,
    tag: String,
) {
    var expanded by remember { mutableStateOf(false) }
    NavigationRow(
        modifier = Modifier.testTag("${tag}_preference"),
        title = title,
        value = label(selected),
        glyph = glyph,
        onClick = { expanded = true },
        enabled = enabled,
        trailingContent = {
            Box(modifier = Modifier.testTag("${tag}_menu_anchor")) {
                LoomIcon(glyph = Glyph.CHEVRON_DOWN, decorative = true)
                LoomMenu(
                    modifier = Modifier.testTag("${tag}_menu"),
                    expanded = expanded && enabled,
                    onDismiss = { expanded = false },
                ) {
                    choices.forEach { choice ->
                        LoomMenuItem(
                            text = label(choice),
                            selected = selected == choice,
                            onClick = {
                                expanded = false
                                onSelected(choice)
                            },
                        )
                    }
                }
            }
        },
    )
}
