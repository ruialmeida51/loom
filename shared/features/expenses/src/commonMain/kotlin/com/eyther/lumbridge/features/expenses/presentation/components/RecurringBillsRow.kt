package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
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

private val TileSize = 40.dp
private val ChevronSize = 18.dp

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
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.SKY).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .testTag("recurring_bills_row")
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            IconTile(
                glyph = Glyph.REPEAT,
                size = TileSize,
                tone = LoomTone.SKY,
                raised = true,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (summary.billCount == 0) {
                        stringResource(Res.string.ui_recurring_expenses)
                    } else {
                        pluralStringResource(
                            Res.plurals.bills_regular,
                            summary.billCount,
                            summary.billCount,
                        )
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            summary.nextAmount?.let {
                Text(text = it, style = MaterialTheme.typography.titleMedium)
            }
            LoomIcon(
                modifier = Modifier.size(ChevronSize),
                glyph = Glyph.CHEVRON_RIGHT,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
    }
}
