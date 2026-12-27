package com.eyther.lumbridge.core.presentation.components.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private val MenuWidth = 220.dp
private val MenuElevation = 8.dp
private val MenuItemPadding = PaddingValues(horizontal = 12.dp)
private val MenuItemInset = 6.dp // The chosen line is a rounded block inside the menu.
private val MenuCheckSize = 20.dp

/** The one pop-up menu: a white card floating over the page, anchored to what opened it. */
@Composable
fun LoomMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        modifier = modifier.widthIn(min = MenuWidth),
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 0.dp,
        shadowElevation = MenuElevation,
        content = content,
    )
}

/** One line of a [LoomMenu]. [selected] ticks the current choice; null when nothing is chosen. */
@Composable
fun LoomMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    selected: Boolean? = null,
) {
    DropdownMenuItem(
        modifier = modifier
            .padding(horizontal = MenuItemInset)
            .clip(MaterialTheme.shapes.small)
            .then(
                if (selected == true) {
                    Modifier.background(LoomColors.tone(LoomTone.MINT).container)
                } else {
                    Modifier
                },
            )
            .semantics { selected?.let { this.selected = it } },
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected == true) FontWeight.SemiBold else FontWeight.Medium,
                color = when {
                    !enabled -> LocalContentColor.current
                    destructive -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingIcon = if (selected == true) {
            {
                LoomIcon(
                    modifier = Modifier.size(MenuCheckSize),
                    glyph = Glyph.CHECK,
                    tint = MaterialTheme.colorScheme.primary,
                    decorative = true,
                )
            }
        } else {
            null
        },
        enabled = enabled,
        contentPadding = MenuItemPadding,
        onClick = onClick,
    )
}
