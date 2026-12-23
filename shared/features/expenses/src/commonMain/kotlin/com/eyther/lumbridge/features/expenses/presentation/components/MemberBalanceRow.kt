package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.isGuest
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_even
import com.eyther.lumbridge.features.expenses.generated.resources.balance_gets_back
import com.eyther.lumbridge.features.expenses.generated.resources.balance_owes
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.guest_outside
import com.eyther.lumbridge.features.expenses.generated.resources.guest_owed
import com.eyther.lumbridge.features.expenses.generated.resources.guest_owes
import com.eyther.lumbridge.features.expenses.presentation.model.MemberBalanceUi
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MemberBalanceRow(member: MemberBalanceUi, modifier: Modifier = Modifier) {
    val statusColor = when {
        member.balance.isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        member.balance.isOwed -> LoomColors.positive
        else -> LoomColors.tone(LoomTone.PEACH).content
    }
    Row(
        modifier = modifier.padding(
            horizontal = LoomSpacing.content,
            vertical = LoomSpacing.medium,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = member.member.id,
            name = member.member.name,
            picturePath = member.member.avatarPath,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = member.member.name.ifBlank { stringResource(Res.string.former_member) },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = standingText(member),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = member.balance.signedAmount,
            style = MaterialTheme.typography.titleMedium,
            color = statusColor,
        )
    }
}

@Composable
private fun standingText(member: MemberBalanceUi): String {
    val isGuest = member.member.isGuest
    return stringResource(
        when {
            member.balance.isSettled && isGuest -> Res.string.guest_outside
            member.balance.isSettled -> Res.string.balance_even
            member.balance.isOwed && isGuest -> Res.string.guest_owed
            member.balance.isOwed -> Res.string.balance_gets_back
            isGuest -> Res.string.guest_owes
            else -> Res.string.balance_owes
        },
    )
}
