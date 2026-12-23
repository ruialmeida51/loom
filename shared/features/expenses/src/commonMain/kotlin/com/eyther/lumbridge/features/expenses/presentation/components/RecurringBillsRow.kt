package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bills_next
import com.eyther.lumbridge.features.expenses.generated.resources.bills_regular
import com.eyther.lumbridge.features.expenses.generated.resources.recurring_summary_empty
import com.eyther.lumbridge.features.expenses.generated.resources.recurring_summary_paused
import com.eyther.lumbridge.features.expenses.generated.resources.ui_recurring_expenses
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringSummaryUi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The way into recurring bills from the ledger, naming the next one due. A tinted container rather
 * than a ledger card, so it never reads as one more expense at the top of the history.
 */
@Composable
internal fun RecurringBillsRow(
    summary: RecurringSummaryUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = when {
        summary.nextTitle != null && summary.nextOn != null ->
            stringResource(
                Res.string.bills_next,
                summary.nextTitle,
                calendarDateText(day = summary.nextOn.dayOfMonth, month = summary.nextOn.month),
            )
        summary.pausedCount > 0 ->
            pluralStringResource(
                Res.plurals.recurring_summary_paused,
                summary.pausedCount,
                summary.pausedCount,
            )
        else -> stringResource(Res.string.recurring_summary_empty)
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = LoomColors.tone(LoomTone.SKY).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        NavigationRow(
            modifier = Modifier.testTag("recurring_bills_row"),
            title = if (summary.billCount == 0) {
                stringResource(Res.string.ui_recurring_expenses)
            } else {
                pluralStringResource(
                    Res.plurals.bills_regular,
                    summary.billCount,
                    summary.billCount,
                )
            },
            description = description,
            value = summary.nextAmount,
            glyph = Glyph.REPEAT,
            glyphTone = LoomTone.SKY,
            onClick = onClick,
        )
    }
}
