package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

private val RepeatSlot = 48.dp
private val RepeatGlyphSize = 18.dp
private const val DISABLED_ALPHA = 0.5f

/** A repeating chore on a later day, there to be seen rather than done. */
@Composable
internal fun PlanRepeatRow(
    repeat: PlanItemUi.Repeat,
    userId: String,
    first: Boolean,
    last: Boolean,
    enabled: Boolean,
) {
    val whose = repeat.assignee?.let {
        if (it.id == userId) stringResource(Res.string.task_you_inline) else it.name
    }
    TaskRowLayout(
        modifier = Modifier
            .cardSegment(first = first, last = last)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .semantics(mergeDescendants = true) {},
        title = repeat.title,
        detail = listOfNotNull(taskRepeatText(repeat.recurrence), whose)
            .joinToString()
            .replaceFirstChar { it.uppercase() },
        muted = false,
        leading = {
            Box(modifier = Modifier.size(RepeatSlot), contentAlignment = Alignment.Center) {
                LoomIcon(
                    modifier = Modifier.size(RepeatGlyphSize),
                    glyph = Glyph.REPEAT,
                    tint = MaterialTheme.colorScheme.outline,
                    decorative = true,
                )
            }
        },
    )
}
