package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors

private val CheckCircleTouchSize = 48.dp
private val CheckCircleSize = 22.dp
private val CheckCircleGlyphSize = 14.dp
private val CheckCircleBorderWidth = 2.dp

/**
 * The round checklist control used by shopping and tasks. With [onCheckedChange] null the parent
 * owns the toggle; [muted] (the default then) draws the faint ring of rows that cannot be checked
 * yet, so a parent-toggled row passes `muted = false`. [onHero] recolours it for the hero card.
 */
@Composable
fun CheckCircle(
    checked: Boolean,
    onCheckedChange: ((checked: Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    muted: Boolean = onCheckedChange == null,
    onHero: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val fillColor = if (onHero) LoomColors.onHero else colors.primary
    val glyphColor = if (onHero) LoomColors.hero else colors.onPrimary
    val ringColor = when {
        onHero -> LoomColors.onHero
        muted -> colors.outlineVariant
        else -> colors.outline
    }
    Box(
        modifier = modifier
            .size(CheckCircleTouchSize)
            .then(
                if (onCheckedChange == null) Modifier
                else
                    Modifier.toggleable(
                        value = checked,
                        enabled = enabled,
                        role = Role.Checkbox,
                        onValueChange = onCheckedChange,
                    ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(CheckCircleSize)
                .alpha(if (enabled || onCheckedChange == null) 1f else 0.5f)
                .clip(CircleShape)
                .then(
                    if (checked) Modifier.background(fillColor)
                    else
                        Modifier.border(
                            BorderStroke(CheckCircleBorderWidth, ringColor),
                            CircleShape,
                        ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked)
                LoomIcon(
                    modifier = Modifier.size(CheckCircleGlyphSize),
                    glyph = Glyph.CHECK,
                    tint = glyphColor,
                    decorative = true,
                )
        }
    }
}
