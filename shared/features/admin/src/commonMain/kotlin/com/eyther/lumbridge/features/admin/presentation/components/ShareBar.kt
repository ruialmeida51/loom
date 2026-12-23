package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone

private val BarHeight = 8.dp

/** One share of a whole, written out and drawn. [warning] marks a share that is getting too big. */
@Composable
internal fun ShareBar(
    title: String,
    value: String,
    percent: Int,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        FigureLine(title = title, value = value)
        // The line above already says it.
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth().height(BarHeight).clearAndSetSemantics {},
            progress = { percent / 100f },
            color = if (warning) LoomColors.tone(LoomTone.PEACH).content else LoomColors.action,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}
