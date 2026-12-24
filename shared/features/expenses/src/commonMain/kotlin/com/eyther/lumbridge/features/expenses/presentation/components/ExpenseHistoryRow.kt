package com.eyther.lumbridge.features.expenses.presentation.components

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.cardSegmentShape
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.history_receipt
import com.eyther.lumbridge.features.expenses.generated.resources.history_recurring
import com.eyther.lumbridge.features.expenses.generated.resources.history_settled_up
import com.eyther.lumbridge.features.expenses.generated.resources.history_with_detail
import com.eyther.lumbridge.features.expenses.generated.resources.standing_lent
import com.eyther.lumbridge.features.expenses.generated.resources.standing_not_involved
import com.eyther.lumbridge.features.expenses.generated.resources.standing_only_yours
import com.eyther.lumbridge.features.expenses.generated.resources.standing_owe
import com.eyther.lumbridge.features.expenses.presentation.mapper.paidAmountText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTone
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseHistoryItemUi
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseStandingUi
import kotlin.time.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

private val EntryIconSize = 44.dp // Shared by expenses and recorded payments.

// Matches the overview list's item spacing, which the joined card bridges.
internal val HistoryRowGap = LoomSpacing.small

@Composable
internal fun ExpenseHistoryRow(
    item: ExpenseHistoryItemUi,
    enabled: Boolean,
    first: Boolean,
    last: Boolean,
    day: LocalDate,
    onOpen: (expense: ExpenseDomain) -> Unit,
    onOpenPayment: (settlement: SettlementDomain) -> Unit,
) {
    val currentYear = remember {
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year
    }
    // The day above the rows says when they were added; a record from another day says so itself.
    val date = if (item.calendarDate == day) {
        null
    } else {
        calendarShortDateText(item.calendarDate, currentYear = currentYear)
    }
    when (item) {
        is ExpenseHistoryItemUi.Purchase -> {
            val details = listOfNotNull(
                paidAmountText(
                    name = item.payerName,
                    isYou = item.isPayerCurrentUser,
                    amount = item.amount,
                ),
                item.originalAmount,
                if (item.expense.hasReceipt) stringResource(Res.string.history_receipt) else null,
                date,
            )
            HistoryCard(
                title = item.expense.title,
                subtitle = listed(details),
                glyph = item.expense.category.toGlyph(),
                tone = item.expense.category.toTone(),
                recurring = item.expense.recurring,
                enabled = enabled,
                first = first,
                last = last,
                cardTag = "expense_card_${item.expense.id}",
                onOpen = { onOpen(item.expense) },
                trailing = { StandingText(standing = item.standing) },
            )
        }
        is ExpenseHistoryItemUi.Repayment ->
            HistoryCard(
                title = paymentTitle(
                    fromName = item.fromName,
                    toName = item.toName,
                    isUserSender = item.isUserSender,
                    isUserRecipient = item.isUserRecipient,
                ),
                subtitle = listed(
                    listOfNotNull(stringResource(Res.string.history_settled_up), date),
                ),
                glyph = Glyph.CHECK,
                tone = LoomTone.MINT,
                enabled = enabled,
                first = first,
                last = last,
                cardTag = "payment_card_${item.settlement.id}",
                onOpen = { onOpenPayment(item.settlement) },
                trailing = {
                    Text(text = item.amount, style = MaterialTheme.typography.titleMedium)
                },
            )
    }
}

/** Short facts on one line, such as "You paid €15.00, receipt". */
@Composable
private fun listed(details: List<String>): String {
    var line = details.first()
    details.drop(1).forEach { line = stringResource(Res.string.history_with_detail, line, it) }
    return line
}

/** What an expense means for the reader. The words say it; the colour only helps to scan. */
@Composable
private fun StandingText(standing: ExpenseStandingUi) {
    when (standing) {
        is ExpenseStandingUi.Lent ->
            StandingAmount(
                label = stringResource(Res.string.standing_lent),
                amount = standing.amount,
                color = LoomColors.positive,
            )
        is ExpenseStandingUi.Owes ->
            StandingAmount(
                label = stringResource(Res.string.standing_owe),
                amount = standing.amount,
                color = LoomColors.tone(LoomTone.PEACH).content,
            )
        is ExpenseStandingUi.OnlyYours ->
            QuietStanding(text = stringResource(Res.string.standing_only_yours))
        is ExpenseStandingUi.NotInvolved ->
            QuietStanding(text = stringResource(Res.string.standing_not_involved))
    }
}

@Composable
private fun StandingAmount(label: String, amount: String, color: Color) {
    Column(horizontalAlignment = Alignment.End) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = color)
        Text(text = amount, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun QuietStanding(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * One compact geometry for both kinds of ledger record: what and who on the left and, in
 * [trailing], what it comes to on the right. Edit and Delete live on the record's own screen.
 */
@Composable
private fun HistoryCard(
    title: String,
    subtitle: String,
    glyph: Glyph,
    tone: LoomTone,
    enabled: Boolean,
    first: Boolean,
    last: Boolean,
    cardTag: String,
    onOpen: () -> Unit,
    trailing: @Composable () -> Unit,
    recurring: Boolean = false,
) {
    val recurringLabel = stringResource(Res.string.history_recurring)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .cardSegment(first = first, last = last, gap = HistoryRowGap)
            .testTag(cardTag),
        onClick = onOpen,
        enabled = enabled,
        shape = cardSegmentShape(first = first, last = last),
        color = Color.Transparent,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            IconTile(glyph = glyph, size = EntryIconSize, tone = tone)
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        modifier = Modifier.weight(1f, fill = false),
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    // Recurring bills keep their category icon and get a small repeat mark.
                    if (recurring)
                        LoomIcon(
                            modifier = Modifier.size(16.dp).semantics {
                                contentDescription = recurringLabel
                            },
                            glyph = Glyph.REPEAT,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            decorative = true,
                        )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            trailing()
        }
    }
}
