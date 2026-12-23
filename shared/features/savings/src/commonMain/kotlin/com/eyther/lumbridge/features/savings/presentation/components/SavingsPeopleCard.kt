package com.eyther.lumbridge.features.savings.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.AmountBar
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.savings.generated.resources.Res
import com.eyther.lumbridge.features.savings.generated.resources.savings_former
import com.eyther.lumbridge.features.savings.generated.resources.savings_you
import com.eyther.lumbridge.features.savings.presentation.mapper.toMoney
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.firstOrNull
import org.jetbrains.compose.resources.stringResource

private val PersonAvatarSize = 32.dp

/** What each person put aside, next to the others. */
@Composable
internal fun SavingsPeopleCard(
    shares: ImmutableList<Pair<String, Long>>,
    members: ImmutableList<MemberDomain>,
    userId: String,
    currency: String,
) {
    val total = shares.sumOf { (_, saved) -> maxOf(saved, 0) }
    LoomCard {
        shares.forEach { (memberId, saved) ->
            val member = members.firstOrNull { it.id == memberId }
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
                ) {
                    MemberAvatar(
                        memberId = memberId,
                        name = member?.name,
                        picturePath = member?.avatarPath,
                        size = PersonAvatarSize,
                    )
                    Text(
                        modifier = Modifier.weight(1f),
                        text = if (memberId == userId) stringResource(Res.string.savings_you)
                        else member?.name ?: stringResource(Res.string.savings_former),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = saved.toMoney(currency = currency).formattedShort(),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                AmountBar(
                    fraction = if (total == 0L) 0f else saved.toFloat() / total,
                    color = LoomColors.member(memberId),
                )
            }
        }
    }
}
