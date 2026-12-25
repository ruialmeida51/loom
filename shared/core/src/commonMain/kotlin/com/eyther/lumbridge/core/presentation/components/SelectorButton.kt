package com.eyther.lumbridge.core.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The caret hugs short labels and remains visible beside ellipsized text. [expanded] rotates it for
 * disclosure rows; callers own the open state and its localized accessibility description. [menu]
 * places a caller-owned popup at the caret rather than the full row's leading edge.
 */
@Composable
fun SelectorButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expanded: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.titleLarge,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
    menu: (@Composable () -> Unit)? = null,
) {
    val caretColor = MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        modifier = modifier.heightIn(min = 48.dp).semantics { role = Role.Button },
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f, fill = false),
                text = text,
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box {
                Canvas(Modifier.size(18.dp).rotate(if (expanded) 180f else 0f)) {
                    val width = size.width
                    val height = size.height
                    drawLine(
                        caretColor,
                        Offset(width * .25f, height * .4f),
                        Offset(width * .5f, height * .65f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        caretColor,
                        Offset(width * .5f, height * .65f),
                        Offset(width * .75f, height * .4f),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                menu?.invoke()
            }
        }
    }
}
