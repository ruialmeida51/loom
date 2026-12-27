package com.eyther.lumbridge.features.savings.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.domain.model.toMoney
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_close
import com.eyther.lumbridge.features.savings.presentation.mapper.entryAmountColor
import com.eyther.lumbridge.features.savings.presentation.mapper.entryTitleText
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val PersonAvatarSize = 40.dp

/**
 * One time money went in or out, to read. [menu] is for deleting it: an entry is never changed,
 * only taken away and written again.
 */
@Composable
fun SavingsEntryBottomSheet(
    entry: SavingsEntryDomain,
    member: MemberDomain?,
    isYou: Boolean,
    currency: String,
    today: LocalDate,
    menu: @Composable () -> Unit,
    onClose: () -> Unit,
) {
    FormBottomSheet(
        title = entryTitleText(entry = entry, member = member, isYou = isYou),
        onDismiss = onClose,
        dismissLabel = stringResource(Res.string.savings_close),
        menu = menu,
    ) {
        Row(
            modifier = Modifier.testTag("savings_entry_details"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            MemberAvatar(
                memberId = entry.memberId,
                name = member?.name,
                picturePath = member?.avatarPath,
                size = PersonAvatarSize,
            )
            Text(
                text = entry.amountMinor.toMoney(currency = currency).formatted(),
                style = MaterialTheme.typography.displaySmall,
                color = entryAmountColor(entry = entry),
            )
        }
        Text(
            text = dayText(day = entry.happenedOn, today = today),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (entry.note.isNotEmpty())
            Text(text = entry.note, style = MaterialTheme.typography.bodyLarge)
    }
}
