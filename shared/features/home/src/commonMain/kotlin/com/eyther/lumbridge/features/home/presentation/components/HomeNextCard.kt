package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_next_cooks
import com.eyther.lumbridge.features.home.generated.resources.home_next_day_time
import com.eyther.lumbridge.features.home.generated.resources.home_next_detail
import com.eyther.lumbridge.features.home.generated.resources.home_next_dinner
import com.eyther.lumbridge.features.home.generated.resources.home_next_tonight
import com.eyther.lumbridge.features.home.generated.resources.home_next_turn
import com.eyther.lumbridge.features.home.generated.resources.home_next_you_cook
import com.eyther.lumbridge.features.home.generated.resources.home_next_your_turn
import com.eyther.lumbridge.features.home.generated.resources.member_profile_you
import com.eyther.lumbridge.features.home.presentation.model.HomeNextUi
import com.eyther.lumbridge.features.tasks.presentation.components.taskRelativeDayText
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val NextRowHeight = 56.dp
private val NextAvatarSize = 28.dp

/** What is coming up, to read rather than tick: each row opens the tab it lives in. */
@Composable
internal fun HomeNextCard(
    next: ImmutableList<HomeNextUi>,
    onPlan: () -> Unit,
    onMoney: () -> Unit,
    onDinner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupedSurface(modifier = modifier.testTag("home_next")) {
        next.forEachIndexed { index, item ->
            if (index > 0) LoomDivider()
            when (item) {
                is HomeNextUi.Chore -> ChoreRow(chore = item, onClick = onPlan)
                is HomeNextUi.Dinner -> DinnerRow(dinner = item, onClick = onDinner)
                is HomeNextUi.Bill -> BillRow(bill = item, onClick = onMoney)
            }
        }
    }
}

/** A late chore says so in words as well as in the error colour. */
@Composable
private fun ChoreRow(chore: HomeNextUi.Chore, onClick: () -> Unit) {
    val assignee = chore.task.assignee
    val time = chore.task.date?.time
    val day = taskRelativeDayText(chore.daysFromToday)
    val whenText = when {
        time == null -> day
        chore.daysFromToday == 0 -> time
        else -> stringResource(Res.string.home_next_day_time, day, time)
    }
    val who = if (chore.mine) stringResource(Res.string.member_profile_you) else assignee?.name
    NextRow(
        tag = "home_next_chore",
        glyph = Glyph.TASKS,
        tone = LoomTone.MINT,
        title = chore.task.title,
        detail = when {
            who == null -> whenText
            !chore.takesTurns || chore.daysFromToday == 0 ->
                stringResource(Res.string.home_next_detail, who, whenText)
            chore.mine -> stringResource(Res.string.home_next_your_turn, whenText)
            else -> stringResource(Res.string.home_next_turn, whenText, who)
        },
        detailColor = if (chore.daysFromToday < 0) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        onClick = onClick,
    ) {
        assignee?.let {
            MemberAvatar(
                memberId = it.memberId,
                name = it.name,
                picturePath = it.avatarPath,
                size = NextAvatarSize,
            )
        }
    }
}

@Composable
private fun DinnerRow(dinner: HomeNextUi.Dinner, onClick: () -> Unit) {
    NextRow(
        tag = "home_next_dinner",
        glyph = Glyph.CUP,
        tone = LoomTone.PEACH,
        title = stringResource(Res.string.home_next_dinner, dinner.title),
        detail = when {
            dinner.mine -> stringResource(Res.string.home_next_you_cook)
            dinner.cook != null -> stringResource(Res.string.home_next_cooks, dinner.cook.name)
            else -> stringResource(Res.string.home_next_tonight)
        },
        detailColor = MaterialTheme.colorScheme.onSurfaceVariant,
        onClick = onClick,
    ) {
        dinner.cook?.let {
            MemberAvatar(
                memberId = it.id,
                name = it.name,
                picturePath = it.avatarPath,
                size = NextAvatarSize,
            )
        }
    }
}

@Composable
private fun BillRow(bill: HomeNextUi.Bill, onClick: () -> Unit) {
    NextRow(
        tag = "home_next_bill",
        glyph = Glyph.REPEAT,
        tone = LoomTone.SKY,
        title = bill.title,
        detail = taskRelativeDayText(bill.daysFromToday),
        detailColor = MaterialTheme.colorScheme.onSurfaceVariant,
        onClick = onClick,
    ) {
        Text(text = bill.amount, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun NextRow(
    tag: String,
    glyph: Glyph,
    tone: LoomTone,
    title: String,
    detail: String,
    detailColor: Color,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = NextRowHeight)
            .padding(horizontal = 14.dp, vertical = LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        IconTile(glyph = glyph, tone = tone, size = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = detailColor,
            )
        }
        trailing()
    }
}

/** Three rows' worth of placeholders; the real card is rarely shorter or longer by much. */
@Composable
internal fun HomeNextLoading(modifier: Modifier = Modifier) {
    LoadingCard(modifier = modifier)
}
