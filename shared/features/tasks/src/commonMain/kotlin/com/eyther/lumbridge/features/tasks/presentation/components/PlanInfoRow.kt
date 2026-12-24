package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.plan_bill_pays
import com.eyther.lumbridge.features.tasks.generated.resources.plan_bill_you_pay
import com.eyther.lumbridge.features.tasks.generated.resources.task_you_inline
import com.eyther.lumbridge.features.tasks.presentation.mapper.taskRepeatText
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

private val InfoRowMinimumHeight = 56.dp
private const val DISABLED_ALPHA = 0.5f // Out of play while chores are being chosen.

/** A bill in the plan. It is paid by itself, so there is nothing to tick; it opens Money. */
@Composable
internal fun PlanBillRow(
    bill: PlanItemUi.Bill,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    showsDay: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val payer = when {
        bill.paidByYou -> stringResource(Res.string.plan_bill_you_pay)
        bill.payer != null -> stringResource(Res.string.plan_bill_pays, bill.payer.name)
        else -> null
    }
    InfoRow(
        modifier = Modifier
            .testTag("plan_bill_${bill.id}")
            .cardSegment(first = first, last = last, gap = gap)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        glyph = Glyph.REPEAT,
        tone = LoomTone.SKY,
        title = bill.title,
        detail = listOfNotNull(bill.amount, payer).joinToString(),
        enabled = enabled,
    ) {
        if (showsDay) PlanDayLabel(date = bill.day.date, daysFromToday = bill.day.daysFromToday)
    }
}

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
    InfoRow(
        modifier = Modifier.cardSegment(first = first, last = last, gap = gap),
        glyph = Glyph.REPEAT,
        tone = LoomTone.MINT,
        title = repeat.title,
        detail = listOfNotNull(every, whose).joinToString(),
        enabled = enabled,
    ) {}
}

@Composable
private fun InfoRow(
    glyph: Glyph,
    tone: LoomTone,
    title: String,
    detail: String,
    enabled: Boolean,
    modifier: Modifier,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
            .heightIn(min = InfoRowMinimumHeight)
            .padding(horizontal = 14.dp, vertical = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        IconTile(glyph = glyph, tone = tone, size = 32.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing()
    }
}
