package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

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
    PlanGlanceRow(
        glyph = Glyph.REPEAT,
        tone = LoomTone.MINT,
        title = repeat.title,
        detail = listOfNotNull(every, whose).joinToString(),
        first = first,
        last = last,
        gap = gap,
        enabled = enabled,
    )
}
