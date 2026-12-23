package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.presentation.model.SuggestedRepaymentUi

private val PersonSize = 44.dp

/**
 * One proposed transfer and the button that records all of it. Tapping the person opens the payment
 * instead, for part of it or another day. [secondaryAction] sits beside the button.
 */
@Composable
internal fun SettlementSuggestionCard(
    repayment: SuggestedRepaymentUi,
    title: String,
    detail: String,
    prominent: Boolean,
    onSettle: () -> Unit,
    onOpen: () -> Unit,
    secondaryAction: SettlementAction? = null,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .then(
                        if (repayment.canRecord) {
                            Modifier
                                .testTag("record_payment")
                                .clickable(enabled = repayment.recordEnabled, onClick = onOpen)
                        } else {
                            Modifier
                        },
                    )
                    .padding(LoomSpacing.content),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                MemberAvatar(
                    memberId = repayment.counterpartyId,
                    name = repayment.counterpartyName.orEmpty(),
                    picturePath = repayment.counterpartyAvatarPath,
                    size = PersonSize,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    repayment.amount,
                    style = MaterialTheme.typography.titleLarge,
                    color = when {
                        repayment.isCurrentUserSender -> LoomColors.tone(LoomTone.PEACH).content
                        repayment.isCurrentUserRecipient -> LoomColors.positive
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                )
            }
            if (repayment.canRecord)
                Row(
                    modifier = Modifier.padding(
                        start = LoomSpacing.content,
                        end = LoomSpacing.content,
                        bottom = LoomSpacing.content,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                ) {
                    SettleButton(
                        modifier = Modifier.weight(1f),
                        repayment = repayment,
                        prominent = prominent,
                        onClick = onSettle,
                    )
                    secondaryAction?.let {
                        LoomSoftButton(
                            text = it.label,
                            onClick = it.onClick,
                            enabled = repayment.recordEnabled,
                            compact = true,
                        )
                    }
                }
        }
    }
}

/** What else can be done about a repayment, in words short enough to share its row. */
internal data class SettlementAction(val label: String, val onClick: () -> Unit)

@Composable
private fun SettleButton(
    repayment: SuggestedRepaymentUi,
    prominent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val label = recordPaymentText(
        fromName = repayment.fromName,
        toName = repayment.toName,
        isUserSender = repayment.isCurrentUserSender,
        isUserRecipient = repayment.isCurrentUserRecipient,
    )
    val enabled = repayment.recordEnabled || repayment.busy
    val tagged = modifier.testTag("settle_${repayment.counterpartyName}")
    if (prominent)
        LoomButton(
            modifier = tagged,
            text = label,
            onClick = onClick,
            enabled = enabled,
            loading = repayment.busy,
            compact = true,
        )
    else
        LoomSoftButton(
            modifier = tagged,
            text = label,
            onClick = onClick,
            enabled = enabled,
            loading = repayment.busy,
            compact = true,
        )
}
