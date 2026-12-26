package com.eyther.lumbridge.features.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.resources.dayText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.activity_chore
import com.eyther.lumbridge.features.notes.generated.resources.activity_expense
import com.eyther.lumbridge.features.notes.generated.resources.activity_joined
import com.eyther.lumbridge.features.notes.generated.resources.activity_payment
import com.eyther.lumbridge.features.notes.generated.resources.activity_payment_you
import com.eyther.lumbridge.features.notes.generated.resources.activity_saved
import com.eyther.lumbridge.features.notes.generated.resources.activity_shopping
import com.eyther.lumbridge.features.notes.generated.resources.activity_took
import com.eyther.lumbridge.features.notes.generated.resources.activity_unknown_actor
import com.eyther.lumbridge.features.notes.generated.resources.activity_unknown_target
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_chore
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_expense
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_joined
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_payment
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_saved
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_shopping
import com.eyther.lumbridge.features.notes.generated.resources.activity_you_took
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val ActivityAvatarSize = 36.dp

/** One line of news: who, what they did, and when. */
@Composable
fun HouseActivityRow(item: HouseActivityUi, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        MemberAvatar(
            memberId = item.activity.actorId,
            name = item.actor?.name,
            picturePath = item.actor?.avatarPath,
            size = ActivityAvatarSize,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = activityText(item = item), style = MaterialTheme.typography.bodyLarge)
            Text(
                text = listOfNotNull(
                    if (item.happenedOn == item.today) item.time
                    else dayText(day = item.happenedOn, today = item.today),
                    item.activity.amount?.formattedMagnitude(),
                )
                    .joinToString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun activityText(item: HouseActivityUi): String {
    val actor = item.actor.shownName(unknown = Res.string.activity_unknown_actor)
    val subject = item.activity.subject
    return when (item.activity.kind) {
        HouseActivityKindDomain.EXPENSE ->
            if (item.actorIsUser) stringResource(Res.string.activity_you_expense, subject)
            else stringResource(Res.string.activity_expense, actor, subject)
        HouseActivityKindDomain.PAYMENT -> paymentText(item = item, actor = actor)
        HouseActivityKindDomain.CHORE ->
            if (item.actorIsUser) stringResource(Res.string.activity_you_chore, subject)
            else stringResource(Res.string.activity_chore, actor, subject)
        HouseActivityKindDomain.SHOPPING -> shoppingText(item = item, actor = actor)
        HouseActivityKindDomain.SAVINGS -> savingsText(item = item, actor = actor)
        HouseActivityKindDomain.JOINED ->
            if (item.actorIsUser) stringResource(Res.string.activity_you_joined)
            else stringResource(Res.string.activity_joined, actor)
    }
}

@Composable
private fun MemberDomain?.shownName(unknown: StringResource): String =
    this?.name?.ifBlank { null } ?: stringResource(unknown)

@Composable
private fun paymentText(item: HouseActivityUi, actor: String): String {
    val target = item.target.shownName(unknown = Res.string.activity_unknown_target)
    return when {
        item.actorIsUser -> stringResource(Res.string.activity_you_payment, target)
        item.targetIsUser -> stringResource(Res.string.activity_payment_you, actor)
        else -> stringResource(Res.string.activity_payment, actor, target)
    }
}

@Composable
private fun shoppingText(item: HouseActivityUi, actor: String): String {
    val count = item.activity.count
    val first = item.activity.subject
    return if (item.actorIsUser)
        pluralStringResource(Res.plurals.activity_you_shopping, count, count, first)
    else pluralStringResource(Res.plurals.activity_shopping, count, count, first, actor)
}

@Composable
private fun savingsText(item: HouseActivityUi, actor: String): String {
    val goal = item.activity.subject
    val tookOut = (item.activity.amount?.minorUnits ?: 0) < 0
    return when {
        item.actorIsUser && tookOut -> stringResource(Res.string.activity_you_took, goal)
        item.actorIsUser -> stringResource(Res.string.activity_you_saved, goal)
        tookOut -> stringResource(Res.string.activity_took, actor, goal)
        else -> stringResource(Res.string.activity_saved, actor, goal)
    }
}
