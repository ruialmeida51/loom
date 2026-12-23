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
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.cardSegmentShape
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarShortDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.detail_delete
import com.eyther.lumbridge.features.expenses.generated.resources.history_edit
import com.eyther.lumbridge.features.expenses.generated.resources.history_receipt
import com.eyther.lumbridge.features.expenses.generated.resources.history_recurring
import com.eyther.lumbridge.features.expenses.generated.resources.history_settled_up
import com.eyther.lumbridge.features.expenses.generated.resources.history_with_detail
import com.eyther.lumbridge.features.expenses.presentation.mapper.paidText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toGlyph
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTone
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseHistoryItemUi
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
    onEditExpense: (expense: ExpenseDomain) -> Unit,
    onDeleteExpense: (expense: ExpenseDomain) -> Unit,
    onEditSettlement: (settlement: SettlementDomain) -> Unit,
    onDeleteSettlement: (settlement: SettlementDomain) -> Unit,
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
                paidText(name = item.payerName, isYou = item.isPayerCurrentUser),
                item.originalAmount,
                if (item.expense.hasReceipt) stringResource(Res.string.history_receipt) else null,
                date,
            )
            HistoryCard(
                title = item.expense.title,
                subtitle = listed(details),
                amount = item.amount,
                glyph = item.expense.category.toGlyph(),
                recurring = item.expense.recurring,
                person = HistoryPerson(
                    id = item.expense.paidBy,
                    name = item.payerName.orEmpty(),
                    avatarPath = item.payerAvatarPath,
                ),
                tone = item.expense.category.toTone(),
                amountColor = MaterialTheme.colorScheme.onSurface,
                canManage = item.canManage,
                enabled = enabled,
                first = first,
                last = last,
                tag = "expense_actions_${item.expense.id}",
                cardTag = "expense_card_${item.expense.id}",
                onOpen = { onOpen(item.expense) },
                onEdit = { onEditExpense(item.expense) },
                onDelete = { onDeleteExpense(item.expense) },
            )
        }
        is ExpenseHistoryItemUi.Repayment -> {
            val direction = when {
                item.isUserSender -> LoomColors.tone(LoomTone.PEACH).content
                item.isUserRecipient -> LoomColors.positive
                else -> MaterialTheme.colorScheme.onSurface
            }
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
                amount = item.amount,
                glyph = Glyph.CHECK,
                tone = LoomTone.MINT,
                amountColor = direction,
                canManage = item.canManage,
                enabled = enabled,
                first = first,
                last = last,
                tag = "payment_actions_${item.settlement.id}",
                cardTag = "payment_card_${item.settlement.id}",
                onOpen = { onOpenPayment(item.settlement) },
                onEdit = { onEditSettlement(item.settlement) },
                onDelete = { onDeleteSettlement(item.settlement) },
            )
        }
    }
}

/** Short facts on one line, such as "You paid, receipt". */
@Composable
private fun listed(details: List<String>): String {
    var line = details.first()
    details.drop(1).forEach { line = stringResource(Res.string.history_with_detail, line, it) }
    return line
}

/** Who a record is about, shown as a small photo before its subtitle. */
private data class HistoryPerson(val id: String, val name: String, val avatarPath: String?)

/**
 * One compact geometry and anchored overflow for both kinds of ledger record: what and who on the
 * left and how much on the right, so amounts read down as a column.
 */
@Composable
private fun HistoryCard(
    title: String,
    subtitle: String,
    amount: String,
    glyph: Glyph,
    tone: LoomTone,
    amountColor: Color,
    canManage: Boolean,
    enabled: Boolean,
    first: Boolean,
    last: Boolean,
    tag: String,
    cardTag: String,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    person: HistoryPerson? = null,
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    person?.let {
                        MemberAvatar(
                            memberId = it.id,
                            name = it.name,
                            picturePath = it.avatarPath,
                            size = 18.dp,
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(text = amount, style = MaterialTheme.typography.titleMedium, color = amountColor)
            if (canManage)
                ActionMenu(
                    modifier = Modifier.testTag(tag),
                    items = listOf(
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.history_edit),
                            onClick = onEdit,
                            enabled = enabled,
                        ),
                        ActionMenuItem(
                            text = TextResource.Resource(Res.string.detail_delete),
                            onClick = onDelete,
                            enabled = enabled,
                            destructive = true,
                        ),
                    ),
                )
        }
    }
}
