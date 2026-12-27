package com.eyther.lumbridge.core.presentation.components.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import kotlin.String

private val CaretSize = 18.dp

/**
 * A row that says what is set and opens a menu at its caret. Forms use it wherever something is
 * picked, never pills. Only the menu's expansion is transient; the value belongs to the caller.
 * [leading] is for a picture in place of [glyph], and [trailing] for one in place of [value]. The
 * row is tagged [tag], its caret `<tag>_menu_anchor` and its menu `<tag>_menu`.
 */
@Composable
fun MenuRow(
    title: String,
    tag: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    description: String? = null,
    glyph: Glyph? = null,
    glyphTone: LoomTone? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    menu: @Composable ColumnScope.(onDismiss: () -> Unit) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    NavigationRow(
        modifier = modifier.testTag(tag),
        title = title,
        description = description,
        value = value,
        glyph = glyph,
        glyphTone = glyphTone,
        leading = leading,
        enabled = enabled,
        onClick = { expanded = true },
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                trailing?.invoke()
                Box(modifier = Modifier.testTag("${tag}_menu_anchor")) {
                    LoomIcon(
                        modifier = Modifier.size(CaretSize),
                        glyph = Glyph.CHEVRON_DOWN,
                        tint = MaterialTheme.colorScheme.outline,
                        decorative = true,
                    )
                    LoomMenu(
                        modifier = Modifier.testTag("${tag}_menu"),
                        expanded = expanded && enabled,
                        onDismiss = { expanded = false },
                    ) {
                        menu { expanded = false }
                    }
                }
            }
        },
    )
}
