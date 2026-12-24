package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.shortMonthText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomSquircle
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseStatusDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.detail_delete
import com.eyther.lumbridge.features.expenses.generated.resources.history_edit
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancelled
import com.eyther.lumbridge.features.expenses.generated.resources.ui_pause
import com.eyther.lumbridge.features.expenses.generated.resources.ui_paused
import com.eyther.lumbridge.features.expenses.generated.resources.ui_resume
import com.eyther.lumbridge.features.expenses.presentation.mapper.monthlyPayerText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.model.RecurringExpenseUi
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val TileSize = 48.dp
private val WordsWidth = 120.dp

/** A bill that comes back every month, by the day it comes next. Tapping it edits it. */
@Composable
internal fun BillRow(
    row: RecurringExpenseUi,
    first: Boolean,
    last: Boolean,
    busy: Boolean,
    onEdit: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onDeleteRequested: (recurringExpense: RecurringExpenseDomain) -> Unit,
    onControl: (
        recurringExpense: RecurringExpenseDomain,
        action: RecurringExpenseActionDomain,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rule = row.rule
    val colour = if (rule.active) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last, gap = HistoryRowGap)
            .testTag("recurring_bill_${rule.title}")
            .clickable(enabled = row.canManage && !busy, onClick = { onEdit(rule) })
            .padding(
                start = LoomSpacing.content,
                end = if (row.canDelete) LoomSpacing.extraSmall else LoomSpacing.content,
                top = LoomSpacing.medium,
                bottom = LoomSpacing.medium,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        if (rule.active) {
            DayTile(modifier = Modifier.testTag("recurring_next_${rule.title}"), day = row.nextOn)
        } else {
            IconTile(glyph = rule.category.toGlyph(), size = TileSize, tint = colour)
        }
        // Where the words would be left with too little, the amount goes under them.
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).widthIn(min = WordsWidth)) {
                Text(
                    text = rule.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colour,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when (rule.status) {
                        RecurringExpenseStatusDomain.ACTIVE ->
                            monthlyPayerText(name = row.payerName, isYou = row.isPayerCurrentUser)
                        RecurringExpenseStatusDomain.PAUSED -> stringResource(Res.string.ui_paused)
                        RecurringExpenseStatusDomain.CANCELLED ->
                            stringResource(Res.string.ui_cancelled)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = row.amount, style = MaterialTheme.typography.titleMedium, color = colour)
        }
        if (row.canDelete)
            ActionMenu(
                modifier = Modifier.testTag("recurring_actions_${rule.title}"),
                items = buildList {
                    if (row.canManage) {
                        add(
                            ActionMenuItem(
                                text = TextResource.Resource(Res.string.history_edit),
                                onClick = { onEdit(rule) },
                                enabled = !busy,
                            ),
                        )
                        add(
                            ActionMenuItem(
                                text = TextResource.Resource(
                                    if (rule.active) Res.string.ui_pause
                                    else Res.string.ui_resume,
                                ),
                                onClick = { onControl(rule, row.toggleAction) },
                                enabled = !busy,
                            ),
                        )
                    }
                    add(
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.detail_delete),
                            onClick = { onDeleteRequested(rule) },
                            enabled = !busy,
                            destructive = true,
                        ),
                    )
                },
            )
    }
}

/** The day over its month, as large as an icon until the text needs more. */
@Composable
private fun DayTile(day: LocalDate, modifier: Modifier = Modifier) {
    val tone = LoomColors.tone(LoomTone.SKY)
    Column(
        modifier = modifier
            .sizeIn(minWidth = TileSize, minHeight = TileSize)
            .background(color = tone.container, shape = LoomSquircle)
            .padding(horizontal = LoomSpacing.extraSmall),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = day.day.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = tone.content,
        )
        Text(
            text = shortMonthText(day),
            style = MaterialTheme.typography.labelSmall,
            color = tone.content,
        )
    }
}
