package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PillHeight = 40.dp
private val PillGlyphSize = 18.dp
private const val OutlineAlpha = 0.6f
private val PillMaximumWidth = 220.dp
private val PillShadowRoom = 2.dp // Scrolling would cut the shadow otherwise.

/**
 * The one pill used to pick among peers: shopping lists, Money views and similar. The selected
 * pill is solid ink; the others sit on the card surface. [leading] is for a picture, such as a
 * person's avatar. [outlined] is for a filter that stands alone, such as Select all.
 * [glyphTint] is for a pill that opens something rather than picks it.
 */
@Composable
fun PillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingGlyph: Glyph? = null,
    leading: (@Composable () -> Unit)? = null,
    role: Role = Role.Tab,
    enabled: Boolean = true,
    outlined: Boolean = false,
    glyphTint: Color? = null,
) {
    Surface(
        modifier = modifier
            .heightIn(min = PillHeight)
            .widthIn(max = PillMaximumWidth)
            .clip(CircleShape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = role,
                onClick = onClick,
            ),
        shape = CircleShape,
        color = when {
            selected -> MaterialTheme.colorScheme.inverseSurface
            outlined -> Color.Transparent
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.inverseOnSurface
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        shadowElevation = if (!selected && !outlined && LoomColors.cardShadow) 1.dp else 0.dp,
        border = when {
            selected -> null
            outlined ->
                BorderStroke(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = OutlineAlpha),
                )
            else -> BorderStroke(1.dp, LoomColors.cardBorder)
        },
    ) {
        Row(
            modifier = Modifier.padding(
                start = when {
                    leading != null -> 6.dp
                    leadingGlyph != null -> 12.dp
                    else -> 14.dp
                },
                end = 14.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            leading?.invoke()
            leadingGlyph?.let {
                LoomIcon(
                    modifier = Modifier.size(PillGlyphSize),
                    glyph = it,
                    tint = glyphTint ?: LocalContentColor.current,
                    decorative = true,
                )
            }
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * The "+ New list" at the end of a pill row that creates another peer (a list, an account). It
 * looks like the others; the plus and its button role say that it adds.
 */
@Composable
fun AddPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = PillHeight).semantics { role = Role.Button },
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (LoomColors.cardShadow) 1.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LoomIcon(
                modifier = Modifier.size(PillGlyphSize),
                glyph = Glyph.PLUS,
                tint = LocalContentColor.current,
                decorative = true,
            )
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/**
 * A small labelled action beside pills or a title, such as Today on the calendar. [glyphRotation]
 * is read while drawing, so a glyph that turns composes nothing again.
 */
@Composable
fun PillRowAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyph: Glyph? = null,
    enabled: Boolean = true,
    glyphRotation: () -> Float = { 0f },
) {
    Surface(
        modifier = modifier.heightIn(min = 44.dp).semantics { role = Role.Button },
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            glyph?.let {
                LoomIcon(
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = glyphRotation() },
                    glyph = it,
                    tint = LocalContentColor.current,
                    decorative = true,
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

/**
 * Lets a horizontally scrolling row run to the screen edges inside padded content: the row is
 * widened by [bleed] on each side, and should pad its own content by the same amount.
 */
fun Modifier.bleedHorizontally(bleed: Dp): Modifier = layout { measurable, constraints ->
    val extra = (bleed * 2).roundToPx()
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = constraints.minWidth + extra,
            maxWidth = if (constraints.hasBoundedWidth) {
                constraints.maxWidth + extra
            } else {
                constraints.maxWidth
            },
        ),
    )
    layout(placeable.width - extra, placeable.height) { placeable.place(-bleed.roundToPx(), 0) }
}

/** One line of pills that scrolls to the screen edges when it does not fit. */
@Composable
fun PillRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier
            .bleedHorizontally(LoomSpacing.content)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = LoomSpacing.content, vertical = PillShadowRoom),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        content = content,
    )
}
