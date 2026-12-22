package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.item_add_below
import org.jetbrains.compose.resources.stringResource

private val AddGlyphSize = 20.dp

/**
 * Shown on the row being typed in: the next item goes directly below it. It never takes focus,
 * because the row stops being edited, and drops this button, as soon as its field loses it.
 */
@Composable
internal fun ShoppingAddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.item_add_below)
    FilledIconButton(
        modifier = modifier
            .focusProperties { canFocus = false }
            .semantics { contentDescription = label },
        onClick = onClick,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        LoomIcon(
            modifier = Modifier.size(AddGlyphSize),
            glyph = Glyph.PLUS,
            tint = LocalContentColor.current,
            decorative = true,
        )
    }
}
