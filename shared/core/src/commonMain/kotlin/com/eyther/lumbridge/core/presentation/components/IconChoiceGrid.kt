package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private const val COLUMNS = 6
private val ChoiceHeight = 52.dp
private val ChoiceShape = RoundedCornerShape(16.dp)

/** One icon to pick, by its [tag]. The icon's own label names it for screen readers. */
@Immutable
data class IconChoice<T>(val value: T, val glyph: Glyph, val tag: String)

/** Picks the picture of a list or an account from a small grid. */
@Composable
fun <T> IconChoiceGrid(
    choices: List<IconChoice<T>>,
    selected: T,
    onSelected: (value: T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        choices.chunked(COLUMNS).forEach { line ->
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                line.forEach { choice ->
                    ChoiceBox(
                        modifier = Modifier.weight(1f),
                        choice = choice,
                        selected = choice.value == selected,
                        enabled = enabled,
                        onClick = { onSelected(choice.value) },
                    )
                }
                // A short last line keeps the width of the full ones above it.
                repeat(COLUMNS - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun <T> ChoiceBox(
    choice: IconChoice<T>,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .height(ChoiceHeight)
            .clip(ChoiceShape)
            .background(
                if (selected) LoomColors.action
                else MaterialTheme.colorScheme.surfaceContainerLow,
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag(choice.tag),
        contentAlignment = Alignment.Center,
    ) {
        LoomIcon(
            glyph = choice.glyph,
            tint = if (selected) LoomColors.onAction else MaterialTheme.colorScheme.onSurface,
        )
    }
}
