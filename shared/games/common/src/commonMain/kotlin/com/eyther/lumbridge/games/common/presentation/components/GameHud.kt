package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

/**
 * The way out and how it is going, over the top of a board.
 *
 * @param part how far along it is, from 0 to 1.
 * @param extra goes at the end, such as a [FloatingAction].
 */
@Composable
fun GameHud(
    title: String,
    detail: String,
    part: Float,
    leaveLabel: String,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
    extra: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FloatingControl(
            modifier = Modifier.testTag("game_leave"),
            label = leaveLabel,
            onClick = onLeave,
        ) {
            LoomIcon(
                modifier = Modifier.size(22.dp),
                glyph = Glyph.CHEVRON_LEFT,
                decorative = true,
            )
        }
        FloatingSurface(Modifier.weight(1f).height(FloatingControlSize)) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                PartBar(modifier = Modifier.padding(top = 3.dp), part = part)
            }
        }
        extra()
    }
}

@Composable
private fun PartBar(part: Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(5.dp)
            .background(
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = CircleShape,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth(part.coerceIn(0.02f, 1f))
                .height(5.dp)
                .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape),
        )
    }
}
