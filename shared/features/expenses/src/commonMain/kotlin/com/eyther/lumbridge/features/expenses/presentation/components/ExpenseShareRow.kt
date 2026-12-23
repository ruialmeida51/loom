package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.presentation.model.ExpenseShareUi
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExpenseShareRow(share: ExpenseShareUi) {
    Row(
        modifier = Modifier.padding(
            horizontal = LoomSpacing.content,
            vertical = LoomSpacing.medium,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = share.id,
            name = share.name,
            picturePath = share.avatarPath,
        )
        NameWithGuestTag(
            modifier = Modifier.weight(1f),
            name = share.name ?: stringResource(Res.string.former_member),
            isGuest = share.isGuest,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
        )
        Text(text = share.amount, style = MaterialTheme.typography.titleMedium)
    }
}
