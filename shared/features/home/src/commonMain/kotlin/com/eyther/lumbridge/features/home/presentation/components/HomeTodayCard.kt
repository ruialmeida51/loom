package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_all_tasks
import com.eyther.lumbridge.features.home.generated.resources.home_every_day
import com.eyther.lumbridge.features.home.generated.resources.home_every_week
import com.eyther.lumbridge.features.home.generated.resources.home_more_tasks
import com.eyther.lumbridge.features.home.generated.resources.home_nothing_due
import com.eyther.lumbridge.features.home.generated.resources.home_overdue
import com.eyther.lumbridge.features.home.generated.resources.home_tasks_left
import com.eyther.lumbridge.features.home.generated.resources.home_time_every_day
import com.eyther.lumbridge.features.home.generated.resources.home_time_every_week
import com.eyther.lumbridge.features.home.generated.resources.home_today
import com.eyther.lumbridge.features.home.generated.resources.home_tomorrow
import com.eyther.lumbridge.features.home.generated.resources.home_tomorrow_more
import com.eyther.lumbridge.features.home.presentation.model.HomeTaskUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTodayUi
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import com.eyther.lumbridge.features.tasks.presentation.components.taskRelativeDayText
import kotlinx.collections.immutable.PersistentSet
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val CardPadding = 18.dp
private val CheckInset = 5.dp // The 48dp check slot already pads its ring by 13dp.
private val MemberAvatarSize = 24.dp

/**
 * Home's hero: what is due today, ticked off in place, and a glance at tomorrow. The header and
 * the lines that are not tasks open the full list.
 */
@Composable
internal fun HomeTodayCard(
    today: HomeTodayUi,
    completingIds: PersistentSet<String>,
    onComplete: (taskId: String) -> Unit,
    onTasks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("home_today_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.hero,
        contentColor = LoomColors.onHero,
    ) {
        Column {
            TodayHeader(dueCount = today.dueCount, onTasks = onTasks)
            if (today.tasks.isEmpty())
                Text(
                    modifier = Modifier
                        .padding(start = CardPadding, end = CardPadding, bottom = CardPadding)
                        .testTag("home_tasks_empty"),
                    text = stringResource(Res.string.home_nothing_due),
                    style = MaterialTheme.typography.bodyLarge,
                    color = LoomColors.onHeroVariant,
                )
            today.tasks.forEach { task ->
                TodayTaskRow(
                    task = task,
                    completing = task.id in completingIds,
                    onComplete = { onComplete(task.id) },
                )
            }
            if (today.moreCount > 0)
                HeroLine(
                    text = stringResource(Res.string.home_more_tasks, today.moreCount),
                    onClick = onTasks,
                )
            today.tomorrow?.let { task ->
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = CardPadding),
                    color = LoomColors.heroDivider,
                )
                HeroLine(
                    modifier = Modifier.testTag("home_tomorrow"),
                    text = if (today.moreTomorrow == 0) {
                        stringResource(Res.string.home_tomorrow, task.title)
                    } else {
                        stringResource(
                            Res.string.home_tomorrow_more,
                            task.title,
                            today.moreTomorrow,
                        )
                    },
                    onClick = onTasks,
                    leadingContent = task.assignee?.let { person ->
                        {
                            MemberAvatar(
                                modifier = Modifier.size(MemberAvatarSize),
                                memberId = person.memberId,
                                name = person.name,
                                picturePath = person.avatarPath,
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun TodayHeader(dueCount: Int, onTasks: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(Res.string.home_all_tasks),
                onClick = onTasks,
            )
            .testTag("home_all_tasks")
            .heightIn(min = 52.dp)
            .padding(start = CardPadding, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(Res.string.home_today),
            style = MaterialTheme.typography.titleLarge,
        )
        if (dueCount > 0)
            Text(
                text = pluralStringResource(Res.plurals.home_tasks_left, dueCount, dueCount),
                style = MaterialTheme.typography.labelLarge,
                color = LoomColors.onHeroVariant,
            )
        LoomIcon(
            modifier = Modifier.size(18.dp),
            glyph = Glyph.CHEVRON_RIGHT,
            tint = LoomColors.onHeroVariant,
            decorative = true,
        )
    }
}

@Composable
private fun TodayTaskRow(task: HomeTaskUi, completing: Boolean, onComplete: () -> Unit) {
    val details = task.details()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = completing,
                enabled = !completing,
                role = Role.Checkbox,
                onValueChange = { onComplete() },
            )
            .testTag("home_task_${task.id}")
            .heightIn(min = 60.dp)
            .padding(start = CheckInset, end = CardPadding, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CheckCircle(checked = completing, onCheckedChange = null, onHero = true)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (completing) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            details?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LoomColors.onHeroVariant,
                )
            }
        }
        task.assignee?.let { person ->
            Box(Modifier.padding(start = 12.dp)) {
                MemberAvatar(
                    modifier = Modifier.size(MemberAvatarSize),
                    memberId = person.memberId,
                    name = person.name,
                    picturePath = person.avatarPath,
                )
            }
        }
    }
}

/** A full-width line under the tasks that opens the task list. */
@Composable
private fun HeroLine(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = CardPadding, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        leadingContent?.invoke()
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = LoomColors.onHeroVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Overdue comes first, since that is what matters; otherwise the reminder time and repeat. */
@Composable
private fun HomeTaskUi.details(): String? {
    val days = date?.daysFromToday ?: 0
    val time = date?.time
    return when {
        days < 0 -> stringResource(Res.string.home_overdue, taskRelativeDayText(days).lowercase())
        recurrence == TaskRecurrenceDomain.DAILY ->
            if (time == null) stringResource(Res.string.home_every_day)
            else stringResource(Res.string.home_time_every_day, time)
        recurrence == TaskRecurrenceDomain.WEEKLY ->
            if (time == null) stringResource(Res.string.home_every_week)
            else stringResource(Res.string.home_time_every_week, time)
        else -> time
    }
}
