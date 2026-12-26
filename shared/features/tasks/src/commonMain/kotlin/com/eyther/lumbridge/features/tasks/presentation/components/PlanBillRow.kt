package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.tasks.generated.resources.Res
import com.eyther.lumbridge.features.tasks.generated.resources.task_every_month
import com.eyther.lumbridge.features.tasks.presentation.model.PlanItemUi
import org.jetbrains.compose.resources.stringResource

/** A bill on the day it is due. Its row ends with the amount or, among several days, its day. */
@Composable
internal fun PlanBillRow(
    bill: PlanItemUi.Bill,
    showsDay: Boolean,
    first: Boolean,
    last: Boolean,
    gap: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val every = stringResource(Res.string.task_every_month)
    PlanGlanceRow(
        modifier = Modifier.testTag("plan_bill_${bill.title}"),
        glyph = Glyph.REPEAT,
        tone = LoomTone.SKY,
        title = bill.title,
        detail = if (showsDay) {
            listOf(bill.amount, every).joinToString()
        } else {
            every.replaceFirstChar { it.uppercase() }
        },
        first = first,
        last = last,
        gap = gap,
        enabled = enabled,
        onClick = onClick,
    ) {
        if (showsDay) PlanDayLabel(bill.day.date, bill.day.daysFromToday)
        else Text(text = bill.amount, style = MaterialTheme.typography.titleMedium)
    }
}
