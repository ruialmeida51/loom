package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

private val RepeatRowMinimumHeight = 56.dp
private const val DISABLED_ALPHA = 0.5f // Out of play while chores are being chosen.

/** A repeating chore on a later day, there to be seen rather than done. */
@Composable
internal fun PlanRepeatRow(
    repeat: PlanItemUi.Repeat,
    userId: String,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    enabled: Boolean,
) {
    val every = taskRepeatText(repeat.recurrence).orEmpty().replaceFirstChar { it.uppercase() }
    val whose = when (repeat.assignee?.id) {
        userId -> stringResource(Res.string.task_you_inline)
        else -> repeat.assignee?.name
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last, gap = gap)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = RepeatRowMinimumHeight)
            .padding(horizontal = 14.dp, vertical = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        IconTile(glyph = Glyph.REPEAT, tone = LoomTone.MINT, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = repeat.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = listOfNotNull(every, whose).joinToString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
