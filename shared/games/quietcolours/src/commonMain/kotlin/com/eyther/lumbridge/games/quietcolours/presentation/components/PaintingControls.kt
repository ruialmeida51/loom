package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.toolbar.BackIcon
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.SoundControl
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.controls_hide
import com.eyther.lumbridge.games.quietcolours.generated.resources.controls_show
import com.eyther.lumbridge.games.quietcolours.generated.resources.find_piece
import com.eyther.lumbridge.games.quietcolours.generated.resources.leave
import com.eyther.lumbridge.games.quietcolours.generated.resources.percent
import org.jetbrains.compose.resources.stringResource

private val ControlIconSize = 22.dp

/** Back on the left, always there. [content] fills the rest of the row. */
@Composable
internal fun PaintingTopRow(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FloatingControl(label = stringResource(Res.string.leave), onClick = onBack) {
            BackIcon(modifier = Modifier.size(ControlIconSize))
        }
        content()
        SoundControl()
    }
}

/** @param onFind Null when there is nothing left to look for. */
@Composable
internal fun RowScope.PaintingTools(
    title: String,
    percent: Int,
    onFind: (() -> Unit)?,
    onHide: () -> Unit,
) {
    FloatingSurface(modifier = Modifier.weight(1f).height(FloatingControlSize)) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(Res.string.percent, percent),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(6.dp).clearAndSetSemantics {},
                progress = { percent / 100f },
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        }
    }
    if (onFind != null) {
        FloatingControl(label = stringResource(Res.string.find_piece), onClick = onFind) {
            ControlGlyph(Glyph.BULB)
        }
    }
    FloatingControl(label = stringResource(Res.string.controls_hide), onClick = onHide) {
        ControlGlyph(Glyph.EYE_OFF)
    }
}

@Composable
internal fun ShowControls(onShow: () -> Unit) {
    FloatingControl(label = stringResource(Res.string.controls_show), onClick = onShow) {
        ControlGlyph(Glyph.EYE)
    }
}

@Composable
private fun ControlGlyph(glyph: Glyph) {
    LoomIcon(modifier = Modifier.size(ControlIconSize), glyph = glyph, decorative = true)
}
