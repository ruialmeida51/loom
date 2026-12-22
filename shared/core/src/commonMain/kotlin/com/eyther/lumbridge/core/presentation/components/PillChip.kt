package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

private val PillHeight = 40.dp
private val PillGlyphSize = 18.dp
private val PillMaximumWidth = 220.dp

/**
 * The one pill used to pick among peers: shopping lists, Money views and similar. The selected
 * pill is solid ink; the others sit on the card surface. [leading] is for a picture, such as a
 * person's avatar.
 */
@Composable
fun PillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingGlyph: Glyph? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingGlyph: Glyph? = null,
    role: Role = Role.Tab,
    enabled: Boolean = true,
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
        color = if (selected) {
            MaterialTheme.colorScheme.inverseSurface
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.inverseOnSurface
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        shadowElevation = if (!selected && LoomColors.cardShadow) 1.dp else 0.dp,
        border = if (selected) null else BorderStroke(1.dp, LoomColors.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(
                start = when {
                    leading != null -> 6.dp
                    leadingGlyph != null -> 12.dp
                    else -> 16.dp
                },
                end = if (trailingGlyph != null) 10.dp else 16.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            leading?.invoke()
            leadingGlyph?.let {
                LoomIcon(
                    modifier = Modifier.size(PillGlyphSize),
                    glyph = it,
                    tint = LocalContentColor.current,
                    decorative = true,
                )
            }
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            trailingGlyph?.let {
                LoomIcon(
                    modifier = Modifier.size(16.dp),
                    glyph = it,
                    tint = LocalContentColor.current,
                    decorative = true,
                )
            }
        }
    }
}

/**
 * The "+ New list" at the end of a pill row that creates another peer (a list, an account). It is
 * outlined and labelled so it reads as an action, not as another pill to pick.
 */
@Composable
fun AddPill(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = PillHeight).semantics { role = Role.Button },
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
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
 * The line above a pill row: what the pills are on the left and the row's own actions on the
 * right, so the pills can scroll edge to edge with nothing pinned beside them. Share, when a
 * screen offers it, is the first action here, so it sits in the same place on every screen.
 */
@Composable
fun PillRowHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/** A small labelled action for a [PillRowHeader], such as Favourites. */
@Composable
fun PillRowAction(
    label: String,
    glyph: Glyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    glyphRotation: Float = 0f,
) {
    Surface(
        modifier = modifier.heightIn(min = 36.dp),
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LoomIcon(
                modifier = Modifier.size(16.dp).rotate(glyphRotation),
                glyph = glyph,
                tint = LocalContentColor.current,
                decorative = true,
            )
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
